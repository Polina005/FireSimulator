package com.fire.firesimulator.model;

public enum TerrainType {

    CONIFEROUS_FOREST("Хвойный лес", true, 1.2),
    DECIDUOUS_FOREST("Лиственный лес", true, 0.8),
    MIXED_FOREST("Смешанный лес", true, 1.0),
    CLEARING("Поляна", true, 0.9),
    SWAMP("Болото", true, 0.3),
    WATER("Вода", false, 0.0);

    private final String displayName;
    private final boolean burnable;
    private final double spreadCoefficient;

    TerrainType(String displayName, boolean burnable, double spreadCoefficient) {
        this.displayName = displayName;
        this.burnable = burnable;
        this.spreadCoefficient = spreadCoefficient;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isBurnable() {
        return burnable;
    }

    public double getSpreadCoefficient() {
        return spreadCoefficient;
    }
}
