
package com.fire.firesimulator.model;

import java.time.LocalDateTime;
import java.util.List;

public class Experiment {

    private Long id;
    private Long userId;
    private Long templateId;
    private String name;
    private SimulationParameters parameters;
    private LocalDateTime createdAt;
    private int burnedCells;
    private int totalCells;
    private double burnedPercentage;
    private List<Cell> finalMap;
    private List<List<List<String>>> frames;
    private int helicopterSorties;
    private int extinguishedCells;

    public Experiment() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public SimulationParameters getParameters() {
        return parameters;
    }

    public void setParameters(SimulationParameters parameters) {
        this.parameters = parameters;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public int getBurnedCells() {
        return burnedCells;
    }

    public void setBurnedCells(int burnedCells) {
        this.burnedCells = burnedCells;
    }

    public int getTotalCells() {
        return totalCells;
    }

    public void setTotalCells(int totalCells) {
        this.totalCells = totalCells;
    }

    public double getBurnedPercentage() {
        return burnedPercentage;
    }

    public void setBurnedPercentage(double burnedPercentage) {
        this.burnedPercentage = burnedPercentage;
    }

    public List<Cell> getFinalMap() {
        return finalMap;
    }

    public void setFinalMap(List<Cell> finalMap) {
        this.finalMap = finalMap;
    }

    public List<List<List<String>>> getFrames() {
        return frames;
    }

    public void setFrames(List<List<List<String>>> frames) {
        this.frames = frames;
    }

    public int getHelicopterSorties() {
        return helicopterSorties;
    }

    public void setHelicopterSorties(int helicopterSorties) {
        this.helicopterSorties = helicopterSorties;
    }

    public int getExtinguishedCells() {
        return extinguishedCells;
    }

    public void setExtinguishedCells(int extinguishedCells) {
        this.extinguishedCells = extinguishedCells;
    }
}
