
package com.fire.firesimulator.controller;

import com.fire.firesimulator.model.Experiment;
import com.fire.firesimulator.model.MapTemplate;
import com.fire.firesimulator.model.SimulationParameters;
import com.fire.firesimulator.repository.ExperimentRepo;
import com.fire.firesimulator.repository.TemplateRepo;
import com.fire.firesimulator.service.ExperimentService;
import com.fire.firesimulator.service.HelicopterService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/experiments")
@CrossOrigin(origins = "http://localhost:5173")
public class ExperimentApi {

    private final ExperimentService experimentService;
    private final ExperimentRepo experimentRepo;
    private final TemplateRepo templateRepo;

    public ExperimentApi(
            ExperimentService experimentService,
            ExperimentRepo experimentRepo,
            TemplateRepo templateRepo) {
        this.experimentService = experimentService;
        this.experimentRepo = experimentRepo;
        this.templateRepo = templateRepo;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Experiment create(
            @RequestBody CreateExperimentRequest request) {

        MapTemplate template = templateRepo.findById(request.templateId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Шаблон карты не найден."));

        return experimentService.createExperiment(
                template,
                request.parameters(),
                request.userId()
        );
    }

    @GetMapping("/user/{userId}")
    public List<Experiment> history(@PathVariable Long userId) {
        return experimentRepo.findByUserId(userId);
    }

    @GetMapping("/{id}")
    public Experiment getById(@PathVariable Long id) {
        return experimentRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Эксперимент не найден."));
    }

    @PostMapping("/{id}/helicopter")
    public HelicopterService.HelicopterResult callHelicopter(
            @PathVariable Long id) {

        Experiment experiment = experimentRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Эксперимент не найден."));

        return experimentService.callHelicopter(experiment);
    }


    @PostMapping("/{id}/rerun")
    @ResponseStatus(HttpStatus.CREATED)
    public Experiment rerun(@PathVariable Long id) {

        Experiment previousExperiment = experimentRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Эксперимент не найден."));

        MapTemplate template = templateRepo
                .findById(previousExperiment.getTemplateId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Шаблон карты не найден."));

        return experimentService.createExperiment(
                template,
                previousExperiment.getParameters(),
                previousExperiment.getUserId()
        );
    }


    public record CreateExperimentRequest(
            Long userId,
            Long templateId,
            SimulationParameters parameters
    ) {}
}
