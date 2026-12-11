
package com.fire.firesimulator.repository;

import com.fire.firesimulator.model.Experiment;
import com.fire.firesimulator.model.Cell;
import com.fire.firesimulator.model.TerrainType;
import com.fire.firesimulator.model.FireState;
import com.fire.firesimulator.model.SimulationParameters;
import com.fire.firesimulator.model.WeatherConditions;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class ExperimentRepo {

    private final JdbcTemplate jdbcTemplate;

    public ExperimentRepo(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Сохранение нового эксперимента
    public Experiment save(Experiment experiment) {
        SimulationParameters parameters = experiment.getParameters();
        WeatherConditions weather = parameters.getWeatherConditions();

        Long id = jdbcTemplate.queryForObject(
                """
                INSERT INTO experiments
                (user_id, template_id, name, created_at,
                 burned_cells, total_cells, burned_percentage,
                 duration_hours, step_minutes, helicopter_sorties,
                 extinguished_cells, humidity, temperature,
                 wind_speed, wind_direction, variable_wind,
                 ignition_row, ignition_column)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """,
                Long.class,
                experiment.getUserId(),
                experiment.getTemplateId(),
                experiment.getName(),
                experiment.getCreatedAt(),
                experiment.getBurnedCells(),
                experiment.getTotalCells(),
                experiment.getBurnedPercentage(),
                parameters.getDurationHours(),
                parameters.getStepMinutes(),
                experiment.getHelicopterSorties(),
                experiment.getExtinguishedCells(),
                weather.getHumidity().name(),
                weather.getTemperature().name(),
                weather.getWindSpeed(),
                weather.getWindDirection().name(),
                parameters.isVariableWind(),
                parameters.getIgnitionRow(),
                parameters.getIgnitionColumn()
        );

        experiment.setId(id);
        return experiment;
    }

    // Получение списка экспериментов пользователя
    public List<Experiment> findByUserId(Long userId) {
        return jdbcTemplate.query(
                """
                SELECT id, user_id, template_id, name, created_at,
                       burned_cells, total_cells, burned_percentage,
                       duration_hours, step_minutes,
                       helicopter_sorties, extinguished_cells,
                       humidity, temperature, wind_speed,
                       wind_direction, variable_wind,
                       ignition_row, ignition_column
                FROM experiments
                WHERE user_id = ?
                ORDER BY created_at DESC
                """,
                (rs, rowNum) -> {
                    Experiment experiment = new Experiment();

                    experiment.setId(rs.getLong("id"));
                    experiment.setUserId(rs.getLong("user_id"));
                    experiment.setTemplateId(rs.getLong("template_id"));
                    experiment.setName(rs.getString("name"));

                    experiment.setCreatedAt(
                            rs.getTimestamp("created_at").toLocalDateTime()
                    );

                    experiment.setBurnedCells(rs.getInt("burned_cells"));
                    experiment.setTotalCells(rs.getInt("total_cells"));
                    experiment.setBurnedPercentage(
                            rs.getDouble("burned_percentage")
                    );

                    experiment.setHelicopterSorties(
                            rs.getInt("helicopter_sorties")
                    );

                    experiment.setExtinguishedCells(
                            rs.getInt("extinguished_cells")
                    );

                    experiment.setParameters(loadParameters(rs));

                    return experiment;
                },
                userId
        );
    }

    // Получение одного эксперимента по ID
    public Optional<Experiment> findById(Long id) {
        return jdbcTemplate.query(
                """
                SELECT id, user_id, template_id, name, created_at,
                       burned_cells, total_cells, burned_percentage,
                       duration_hours, step_minutes,
                       helicopter_sorties, extinguished_cells,
                       humidity, temperature, wind_speed,
                       wind_direction, variable_wind,
                       ignition_row, ignition_column
                FROM experiments
                WHERE id = ?
                """,
                (rs, rowNum) -> {
                    Experiment experiment = new Experiment();

                    experiment.setId(rs.getLong("id"));
                    experiment.setUserId(rs.getLong("user_id"));
                    experiment.setTemplateId(rs.getLong("template_id"));
                    experiment.setName(rs.getString("name"));

                    experiment.setCreatedAt(
                            rs.getTimestamp("created_at").toLocalDateTime()
                    );

                    experiment.setBurnedCells(rs.getInt("burned_cells"));
                    experiment.setTotalCells(rs.getInt("total_cells"));
                    experiment.setBurnedPercentage(
                            rs.getDouble("burned_percentage")
                    );

                    experiment.setHelicopterSorties(
                            rs.getInt("helicopter_sorties")
                    );

                    experiment.setExtinguishedCells(
                            rs.getInt("extinguished_cells")
                    );

                    experiment.setParameters(loadParameters(rs));
                    experiment.setFinalMap(loadCells(experiment.getId()));

                    return experiment;
                },
                id
        ).stream().findFirst();
    }

    // Восстановление параметров моделирования из записи БД
    private SimulationParameters loadParameters(ResultSet rs)
            throws SQLException {

        SimulationParameters parameters = new SimulationParameters();

        WeatherConditions weather = new WeatherConditions();

        weather.setHumidity(
                WeatherConditions.Humidity.valueOf(
                        rs.getString("humidity")
                )
        );

        weather.setTemperature(
                WeatherConditions.Temperature.valueOf(
                        rs.getString("temperature")
                )
        );

        weather.setWindSpeed(rs.getInt("wind_speed"));

        weather.setWindDirection(
                WeatherConditions.WindDirection.valueOf(
                        rs.getString("wind_direction")
                )
        );

        parameters.setWeatherConditions(weather);
        parameters.setDurationHours(rs.getInt("duration_hours"));
        parameters.setStepMinutes(rs.getInt("step_minutes"));
        parameters.setVariableWind(rs.getBoolean("variable_wind"));
        parameters.setIgnitionRow(rs.getInt("ignition_row"));
        parameters.setIgnitionColumn(rs.getInt("ignition_column"));

        return parameters;
    }

    // Сохранение клеток карты
    public void saveCells(Experiment experiment) {
        String sql = """
                INSERT INTO experiment_cells
                (experiment_id, row_index, column_index,
                 terrain_type, fire_state)
                VALUES (?, ?, ?, ?, ?)
                """;

        for (Cell cell : experiment.getFinalMap()) {
            jdbcTemplate.update(
                    sql,
                    experiment.getId(),
                    cell.getRow(),
                    cell.getColumn(),
                    cell.getTerrainType().name(),
                    cell.getFireState().name()
            );
        }
    }

    // Удаление старых клеток карты
    public void deleteCells(Long experimentId) {
        jdbcTemplate.update(
                "DELETE FROM experiment_cells WHERE experiment_id = ?",
                experimentId
        );
    }

    // Загрузка клеток карты
    private List<Cell> loadCells(Long experimentId) {
        return jdbcTemplate.query(
                """
                SELECT row_index, column_index, terrain_type, fire_state
                FROM experiment_cells
                WHERE experiment_id = ?
                ORDER BY row_index, column_index
                """,
                (rs, rowNum) -> {
                    Cell cell = new Cell(
                            rs.getInt("row_index"),
                            rs.getInt("column_index"),
                            TerrainType.valueOf(
                                    rs.getString("terrain_type")
                            )
                    );

                    cell.setFireState(
                            FireState.valueOf(
                                    rs.getString("fire_state")
                            )
                    );

                    return cell;
                },
                experimentId
        );
    }

    // Обновление статистики и карты эксперимента
    public void update(Experiment experiment) {
        jdbcTemplate.update(
                """
                UPDATE experiments
                SET burned_cells = ?,
                    total_cells = ?,
                    burned_percentage = ?,
                    helicopter_sorties = ?,
                    extinguished_cells = ?
                WHERE id = ?
                """,
                experiment.getBurnedCells(),
                experiment.getTotalCells(),
                experiment.getBurnedPercentage(),
                experiment.getHelicopterSorties(),
                experiment.getExtinguishedCells(),
                experiment.getId()
        );

        deleteCells(experiment.getId());
        saveCells(experiment);
    }
}
