
package com.fire.firesimulator.service;

import com.fire.firesimulator.model.Cell;
import com.fire.firesimulator.model.FireState;
import com.fire.firesimulator.model.SimulationParameters;
import com.fire.firesimulator.model.TerrainType;
import com.fire.firesimulator.model.WeatherConditions;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FireModel {

    private final Random random = new Random();

    private static final int MAP_SIZE = 30;

    public void ignite(
            List<Cell> map,
            int row,
            int column,
            int stepMinutes) {
        Cell cell = findCell(map, row, column);

        if (cell == null || !cell.isBurnable()) {
            throw new IllegalArgumentException(
                    "Нельзя поджечь эту клетку: территория не подходит.");
        }

        cell.setFireState(FireState.BURNING);
        cell.setBurningStepsRemaining(
                getBurningDurationSteps(
                        cell.getTerrainType(),
                        stepMinutes
                )
        );
    }

    public List<Cell> performStep(
            List<Cell> map,
            SimulationParameters parameters) {

        List<Cell> nextMap = new ArrayList<>();

        for (Cell cell : map) {
            Cell copy = new Cell(
                    cell.getRow(),
                    cell.getColumn(),
                    cell.getTerrainType()
            );
            copy.setFireState(cell.getFireState());
            copy.setBurningStepsRemaining(
                    cell.getBurningStepsRemaining()
            );
            nextMap.add(copy);
        }

        // Выбираем направление ветра на текущий шаг.
        WeatherConditions weather = parameters.getWeatherConditions();

        WeatherConditions.WindDirection windDirection =
                weather.getWindDirection();

        if (parameters.isVariableWind()) {
            WeatherConditions.WindDirection[] directions =
                    WeatherConditions.WindDirection.values();

            windDirection = directions[
                    random.nextInt(directions.length)
                    ];
        }

        // Вероятность того, что клетка не загорится
        // от каждого из соседних источников огня.
        double[][] survivalProbability =
                new double[MAP_SIZE][MAP_SIZE];

        for (int row = 0; row < MAP_SIZE; row++) {
            for (int column = 0; column < MAP_SIZE; column++) {
                survivalProbability[row][column] = 1.0;
            }
        }

        int[][] directions = {
                {-1, -1}, {-1, 0}, {-1, 1},
                {0, -1},           {0, 1},
                {1, -1},  {1, 0},  {1, 1}
        };

        // Обрабатываем все горящие клетки исходной карты.
        for (Cell burningCell : map) {

            if (burningCell.getFireState() != FireState.BURNING) {
                continue;
            }

            Cell nextBurningCell = findCell(
                    nextMap,
                    burningCell.getRow(),
                    burningCell.getColumn()
            );

            int remaining = burningCell.getBurningStepsRemaining();

            if (remaining <= 1) {
                nextBurningCell.setFireState(FireState.BURNED);
                nextBurningCell.setBurningStepsRemaining(0);
            } else {
                nextBurningCell.setBurningStepsRemaining(remaining - 1);
            }

            for (int[] direction : directions) {

                int newRow = burningCell.getRow() + direction[0];
                int newColumn = burningCell.getColumn() + direction[1];

                if (newRow < 0 || newRow >= MAP_SIZE
                        || newColumn < 0 || newColumn >= MAP_SIZE) {
                    continue;
                }

                Cell target = findCell(map, newRow, newColumn);

                if (target == null
                        || !target.isBurnable()
                        || target.getFireState() != FireState.UNBURNED) {
                    continue;
                }

                // Не допускаем диагонального перехода через воду.
                if (isDiagonalBlocked(
                        map,
                        burningCell,
                        newRow,
                        newColumn)) {
                    continue;
                }

                double probability = calculateProbability(
                        target,
                        direction,
                        weather,
                        windDirection
                );

                survivalProbability[newRow][newColumn] *=
                        (1.0 - probability);
            }
        }

        // Применяем совокупное воздействие всех соседей.
        for (Cell cell : map) {

            int row = cell.getRow();
            int column = cell.getColumn();

            if (cell.getFireState() != FireState.UNBURNED
                    || !cell.isBurnable()) {
                continue;
            }

            double totalProbability =
                    1.0 - survivalProbability[row][column];

            if (random.nextDouble() < totalProbability) {

                Cell nextCell = findCell(nextMap, row, column);

                nextCell.setFireState(FireState.BURNING);
                nextCell.setBurningStepsRemaining(
                        getBurningDurationSteps(
                                cell.getTerrainType(),
                                parameters.getStepMinutes()
                        )
                );
            }
        }

        return nextMap;
    }

    private double calculateProbability(
            Cell cell,
            int[] direction,
            WeatherConditions weather,
            WeatherConditions.WindDirection windDirection) {

        double probability = 0.25;

        probability *= cell.getTerrainType().getSpreadCoefficient();

        switch (weather.getHumidity()) {
            case LOW -> probability *= 1.4;
            case NORMAL -> probability *= 1.0;
            case HIGH -> probability *= 0.6;
        }

        switch (weather.getTemperature()) {
            case LOW -> probability *= 0.7;
            case MEDIUM -> probability *= 1.0;
            case HIGH -> probability *= 1.3;
        }

        probability *= 1.0 + weather.getWindSpeed() * 0.025;

        if (isDownwind(direction, windDirection)) {
            probability *= 1.5;
        }

        return Math.min(probability, 0.95);
    }

    private boolean isDownwind(
            int[] direction,
            WeatherConditions.WindDirection windDirection) {

        int row = direction[0];
        int column = direction[1];

        return switch (windDirection) {
            case NORTH -> row < 0;
            case NORTH_EAST -> row < 0 && column > 0;
            case EAST -> column > 0;
            case SOUTH_EAST -> row > 0 && column > 0;
            case SOUTH -> row > 0;
            case SOUTH_WEST -> row > 0 && column < 0;
            case WEST -> column < 0;
            case NORTH_WEST -> row < 0 && column < 0;
        };
    }

    private boolean isDiagonalBlocked(
            List<Cell> map,
            Cell source,
            int targetRow,
            int targetColumn) {

        int rowDifference = targetRow - source.getRow();
        int columnDifference = targetColumn - source.getColumn();

        if (Math.abs(rowDifference) != 1
                || Math.abs(columnDifference) != 1) {
            return false;
        }

        Cell firstSideCell = findCell(
                map,
                source.getRow(),
                targetColumn
        );

        Cell secondSideCell = findCell(
                map,
                targetRow,
                source.getColumn()
        );

        return isWater(firstSideCell) || isWater(secondSideCell);
    }

    private boolean isWater(Cell cell) {
        return cell != null
                && cell.getTerrainType() == TerrainType.WATER;
    }

    private int getBurningDurationSteps(
            TerrainType terrainType,
            int stepMinutes) {

        int burningDurationMinutes = switch (terrainType) {
            case CONIFEROUS_FOREST -> 30;
            case DECIDUOUS_FOREST -> 20;
            case MIXED_FOREST -> 25;
            case CLEARING -> 5;
            case SWAMP -> 15;
            case WATER -> 0;
        };

        return (int) Math.ceil(
                (double) burningDurationMinutes / stepMinutes
        );
    }

    private Cell findCell(List<Cell> map, int row, int column) {
        for (Cell cell : map) {
            if (cell.getRow() == row && cell.getColumn() == column) {
                return cell;
            }
        }

        return null;
    }
}
