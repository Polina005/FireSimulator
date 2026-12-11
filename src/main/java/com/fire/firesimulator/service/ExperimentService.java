
package com.fire.firesimulator.service;

import com.fire.firesimulator.model.Cell;
import com.fire.firesimulator.model.Experiment;
import com.fire.firesimulator.model.MapTemplate;
import com.fire.firesimulator.model.SimulationParameters;
import com.fire.firesimulator.repository.ExperimentRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ExperimentService {

    private final SimulationService simulationService;
    private final ResultCalculator resultCalculator;
    private final HelicopterService helicopterService;
    private final ExperimentRepo experimentRepo;

    public ExperimentService(
            ExperimentRepo experimentRepo) {
        this.simulationService = new SimulationService();
        this.resultCalculator = new ResultCalculator();
        this.helicopterService = new HelicopterService();
        this.experimentRepo = experimentRepo;
    }

    @Transactional
    public Experiment createExperiment(
            MapTemplate template,
            SimulationParameters parameters,
            Long userId) {

        Experiment experiment = simulationService.runSimulation(
                template, parameters);

        experiment.setUserId(userId);
        resultCalculator.calculate(experiment);

        experimentRepo.save(experiment);
        experimentRepo.saveCells(experiment);

        return experiment;
    }

    @Transactional
    public HelicopterService.HelicopterResult callHelicopter(
            Experiment experiment) {

        if (experiment == null || experiment.getFinalMap() == null) {
            throw new IllegalArgumentException(
                    "Эксперимент не найден или не содержит карту.");
        }

        if (experiment.getHelicopterSorties() >= 3) {
            throw new IllegalStateException(
                    "Лимит вылетов вертолёта исчерпан.");
        }

        List<Cell> map = experiment.getFinalMap();

        int nextSortie = experiment.getHelicopterSorties() + 1;

        HelicopterService.HelicopterResult result =
                helicopterService.extinguish(map, nextSortie);
        experiment.setExtinguishedCells(
                experiment.getExtinguishedCells()
                        + result.getExtinguishedCells()
        );

        experiment.setHelicopterSorties(nextSortie);
        resultCalculator.calculate(experiment);
        experimentRepo.update(experiment);

        return result;
    }
}
