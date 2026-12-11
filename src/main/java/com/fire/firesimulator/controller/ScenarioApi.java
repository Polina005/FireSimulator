
package com.fire.firesimulator.controller;

import com.fire.firesimulator.model.MapTemplate;
import com.fire.firesimulator.repository.TemplateRepo;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/scenarios")
@CrossOrigin(origins = "http://localhost:5173")
public class ScenarioApi {

    private final TemplateRepo templateRepo;

    public ScenarioApi(TemplateRepo templateRepo) {
        this.templateRepo = templateRepo;
    }

    @GetMapping("/templates")
    public List<MapTemplate> getTemplates() {
        return templateRepo.findAll();
    }

    @GetMapping("/templates/{id}")
    public MapTemplate getTemplate(@PathVariable Long id) {
        return templateRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Шаблон карты не найден."));
    }
}
