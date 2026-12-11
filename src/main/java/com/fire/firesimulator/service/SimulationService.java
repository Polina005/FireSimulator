
package com.fire.firesimulator.service;

import com.fire.firesimulator.model.Cell;
import com.fire.firesimulator.model.Experiment;
import com.fire.firesimulator.model.FireState;
import com.fire.firesimulator.model.MapTemplate;
import com.fire.firesimulator.model.SimulationParameters;

import java.util.ArrayList;
import java.util.List;

public class SimulationService {

    private final FireModel fireModel;

    public SimulationService() {
        this.fireModel = new FireModel();
    }

    public List<Cell> createMap(MapTemplate template) {
        List<Cell> map = new ArrayList<>();

        for (int row = 0; row < template.getRows(); row++) {
            for (int column = 0;
                 column < template.getColumns(); column++) {

                map.add(new Cell(
                        row,
                        column,
                        template.getTerrain()[row][column]
                ));
            }
        }

        return map;
    }


    public Experiment runSimulation(
            MapTemplate template,
            SimulationParameters parameters) {

        validateParameters(template, parameters);

        List<Cell> map = createMap(template);

        fireModel.ignite(
                map,
                parameters.getIgnitionRow(),
                parameters.getIgnitionColumn(),
                parameters.getStepMinutes()
        );

        List<List<List<String>>> frames = new ArrayList<>();

        // Сохраняем начальное состояние карты — сразу после возгорания.
        frames.add(createFrame(map));

        for (int step = 0; step < parameters.getTotalSteps(); step++) {

            boolean hasBurningCells = map.stream()
                    .anyMatch(Cell::isBurning);

            if (!hasBurningCells) {
                break;
            }

            map = fireModel.performStep(map, parameters);

            // Сохраняем состояние карты после каждого шага.
            frames.add(createFrame(map));
        }

        Experiment experiment = new Experiment();
        experiment.setName("Эксперимент распространения пожара");
        experiment.setTemplateId(template.getId());
        experiment.setParameters(parameters);
        experiment.setFinalMap(map);
        experiment.setFrames(frames);

        return experiment;
    }

    private List<List<String>> createFrame(List<Cell> map) {
        List<List<String>> frame = new ArrayList<>();

        for (int row = 0; row < 30; row++) {
            List<String> frameRow = new ArrayList<>();

            for (int column = 0; column < 30; column++) {
                int index = row * 30 + column;
                frameRow.add(map.get(index).getFireState().name());
            }

            frame.add(frameRow);
        }

        return frame;
    }

    private void validateParameters(
            MapTemplate template,
            SimulationParameters parameters) {

        if (template == null || parameters == null) {
            throw new IllegalArgumentException(
                    "Не заданы карта или параметры моделирования.");
        }

        if (template.getRows() != 30 || template.getColumns() != 30) {
            throw new IllegalArgumentException(
                    "Размер карты должен составлять 30 на 30 клеток.");
        }

        if (template.getTerrain() == null
                || template.getTerrain().length != 30) {
            throw new IllegalArgumentException(
                    "Некорректная структура карты.");
        }

        for (int row = 0; row < 30; row++) {
            if (template.getTerrain()[row] == null
                    || template.getTerrain()[row].length != 30) {
                throw new IllegalArgumentException(
                        "Каждая строка карты должна содержать 30 клеток.");
            }
        }

        int ignitionRow = parameters.getIgnitionRow();
        int ignitionColumn = parameters.getIgnitionColumn();

        if (ignitionRow < 0 || ignitionRow >= 30
                || ignitionColumn < 0 || ignitionColumn >= 30) {
            throw new IllegalArgumentException(
                    "Очаг находится за пределами карты.");
        }
    }
}
