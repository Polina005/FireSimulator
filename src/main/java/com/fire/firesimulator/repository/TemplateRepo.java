
package com.fire.firesimulator.repository;

import com.fire.firesimulator.model.MapTemplate;
import com.fire.firesimulator.model.TerrainType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class TemplateRepo {

    private final JdbcTemplate jdbcTemplate;

    public TemplateRepo(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<MapTemplate> findAll() {
        return jdbcTemplate.query(
                "SELECT id, name, description, rows_count, columns_count " +
                        "FROM map_templates ORDER BY id",
                (rs, rowNum) -> new MapTemplate(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getInt("rows_count"),
                        rs.getInt("columns_count"),
                        loadTerrain(rs.getLong("id"))
                )
        );
    }

    public Optional<MapTemplate> findById(Long id) {
        return jdbcTemplate.query(
                "SELECT id, name, description, rows_count, columns_count " +
                        "FROM map_templates WHERE id = ?",
                (rs, rowNum) -> new MapTemplate(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getInt("rows_count"),
                        rs.getInt("columns_count"),
                        loadTerrain(rs.getLong("id"))
                ),
                id
        ).stream().findFirst();
    }

    private TerrainType[][] loadTerrain(Long templateId) {
        TerrainType[][] terrain = new TerrainType[30][30];

        jdbcTemplate.query(
                """
                SELECT row_index, column_index, terrain_type
                FROM template_cells
                WHERE template_id = ?
                """,
                rs -> {
                    int row = rs.getInt("row_index");
                    int column = rs.getInt("column_index");
                    terrain[row][column] =
                            TerrainType.valueOf(rs.getString("terrain_type"));
                },
                templateId
        );

        return terrain;
    }
}
