
package com.fire.firesimulator.model;

public class MapTemplate {

    private Long id;
    private String name;
    private String description;
    private int rows;
    private int columns;
    private TerrainType[][] terrain;

    public MapTemplate() {
    }

    public MapTemplate(Long id, String name, String description,
                       int rows, int columns, TerrainType[][] terrain) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.rows = rows;
        this.columns = columns;
        this.terrain = terrain;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getRows() {
        return rows;
    }

    public void setRows(int rows) {
        this.rows = rows;
    }

    public int getColumns() {
        return columns;
    }

    public void setColumns(int columns) {
        this.columns = columns;
    }

    public TerrainType[][] getTerrain() {
        return terrain;
    }

    public void setTerrain(TerrainType[][] terrain) {
        this.terrain = terrain;
    }
}
