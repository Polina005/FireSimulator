
package com.fire.firesimulator.service;

import com.fire.firesimulator.model.Cell;
import com.fire.firesimulator.model.Experiment;
import com.fire.firesimulator.model.FireState;

import java.util.List;

public class ResultCalculator {

    public void calculate(Experiment experiment) {
        List<Cell> map = experiment.getFinalMap();

        if (map == null || map.isEmpty()) {
            experiment.setBurnedCells(0);
            experiment.setTotalCells(0);
            experiment.setBurnedPercentage(0);
            return;
        }

        int burned = 0;
        int burnable = 0;

        for (Cell cell : map) {

            if (cell.isBurnable()) {
                burnable++;
            }

            if (cell.getFireState() == FireState.BURNED) {
                burned++;
            }
        }

        experiment.setBurnedCells(burned);
        experiment.setTotalCells(burnable);

        double percentage = 0;

        if (burnable > 0) {
            percentage = burned * 100.0 / burnable;
        }

        experiment.setBurnedPercentage(
                Math.round(percentage * 100.0) / 100.0
        );
    }
}
