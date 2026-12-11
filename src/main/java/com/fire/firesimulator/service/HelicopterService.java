
package com.fire.firesimulator.service;

import com.fire.firesimulator.model.Cell;
import com.fire.firesimulator.model.FireState;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class HelicopterService {

    private static final int MAX_SORTIES = 3;
    private static final int MAX_CELLS_PER_SORTIE = 15;
    private static final double SUCCESS_PROBABILITY = 0.70;

    private final Random random = new Random();

    public HelicopterResult extinguish(
            List<Cell> map,
            int sortieNumber) {

        if (sortieNumber < 1 || sortieNumber > MAX_SORTIES) {
            throw new IllegalArgumentException(
                    "Допускается не более трёх вылетов.");
        }

        List<Cell> burningCells = new ArrayList<>();

        for (Cell cell : map) {
            if (cell.getFireState() == FireState.BURNING) {
                burningCells.add(cell);
            }
        }

        int extinguished = 0;
        int attempted = Math.min(
                burningCells.size(), MAX_CELLS_PER_SORTIE);

        for (int i = 0; i < attempted; i++) {
            Cell cell = burningCells.get(i);

            if (random.nextDouble() < SUCCESS_PROBABILITY) {
                cell.setFireState(FireState.EXTINGUISHED);
                cell.setBurningStepsRemaining(0);
                extinguished++;
            }
        }

        return new HelicopterResult(attempted, extinguished);
    }

    public static class HelicopterResult {

        private final int attemptedCells;
        private final int extinguishedCells;

        public HelicopterResult(
                int attemptedCells, int extinguishedCells) {
            this.attemptedCells = attemptedCells;
            this.extinguishedCells = extinguishedCells;
        }

        public int getAttemptedCells() {
            return attemptedCells;
        }

        public int getExtinguishedCells() {
            return extinguishedCells;
        }
    }
}
