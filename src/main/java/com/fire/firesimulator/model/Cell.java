
package com.fire.firesimulator.model;

public class Cell {

    private int row;
    private int column;
    private TerrainType terrainType;
    private FireState fireState;
    private int burningStepsRemaining;

    public Cell() {
        this.fireState = FireState.UNBURNED;
        this.burningStepsRemaining = 0;
    }

    public Cell(int row, int column, TerrainType terrainType) {
        this.row = row;
        this.column = column;
        this.terrainType = terrainType;
        this.fireState = FireState.UNBURNED;
        this.burningStepsRemaining = 0;
    }
    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public int getColumn() {
        return column;
    }

    public void setColumn(int column) {
        this.column = column;
    }

    public TerrainType getTerrainType() {
        return terrainType;
    }

    public void setTerrainType(TerrainType terrainType) {
        this.terrainType = terrainType;
    }

    public FireState getFireState() {
        return fireState;
    }

    public void setFireState(FireState fireState) {
        this.fireState = fireState;
    }

    public boolean isBurning() {
        return fireState == FireState.BURNING;
    }

    public boolean isBurnable() {
        return terrainType != null && terrainType.isBurnable();
    }

    public int getBurningStepsRemaining() {
        return burningStepsRemaining;
    }

    public void setBurningStepsRemaining(int burningStepsRemaining) {
        this.burningStepsRemaining = burningStepsRemaining;
    }
}
