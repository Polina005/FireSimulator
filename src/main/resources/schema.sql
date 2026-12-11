
CREATE TABLE IF NOT EXISTS users (
                                     id BIGSERIAL PRIMARY KEY,
                                     username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255),
    email VARCHAR(255),
    guest BOOLEAN NOT NULL DEFAULT FALSE
    );

CREATE TABLE IF NOT EXISTS terrain_types (
                                             id BIGSERIAL PRIMARY KEY,
                                             code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    burnable BOOLEAN NOT NULL,
    spread_coefficient DOUBLE PRECISION NOT NULL
    );

CREATE TABLE IF NOT EXISTS map_templates (
                                             id BIGSERIAL PRIMARY KEY,
                                             name VARCHAR(150) NOT NULL UNIQUE,
    description TEXT,
    rows_count INTEGER NOT NULL DEFAULT 30,
    columns_count INTEGER NOT NULL DEFAULT 30
    );

CREATE TABLE IF NOT EXISTS template_cells (
                                              id BIGSERIAL PRIMARY KEY,
                                              template_id BIGINT NOT NULL
                                              REFERENCES map_templates(id) ON DELETE CASCADE,
    row_index INTEGER NOT NULL,
    column_index INTEGER NOT NULL,
    terrain_type VARCHAR(50) NOT NULL,
    UNIQUE (template_id, row_index, column_index)
    );

CREATE TABLE IF NOT EXISTS experiments (
                                           id BIGSERIAL PRIMARY KEY,
                                           user_id BIGINT REFERENCES users(id),
    template_id BIGINT REFERENCES map_templates(id),
    name VARCHAR(200) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    burned_cells INTEGER NOT NULL DEFAULT 0,
    total_cells INTEGER NOT NULL DEFAULT 0,
    burned_percentage DOUBLE PRECISION NOT NULL DEFAULT 0,
    duration_hours INTEGER NOT NULL,
    step_minutes INTEGER NOT NULL,
    helicopter_sorties INTEGER NOT NULL DEFAULT 0
    );

CREATE TABLE IF NOT EXISTS experiment_cells (
                                                id BIGSERIAL PRIMARY KEY,
                                                experiment_id BIGINT NOT NULL
                                                REFERENCES experiments(id) ON DELETE CASCADE,
    row_index INTEGER NOT NULL,
    column_index INTEGER NOT NULL,
    terrain_type VARCHAR(50) NOT NULL,
    fire_state VARCHAR(30) NOT NULL,
    UNIQUE (experiment_id, row_index, column_index)
    );

CREATE OR REPLACE VIEW v_experiment_comparison AS
SELECT
    e.id,
    e.name,
    e.created_at,
    e.burned_cells,
    e.total_cells,
    e.burned_percentage,
    e.duration_hours,
    e.step_minutes,
    u.username,
    mt.name AS template_name
FROM experiments e
         LEFT JOIN users u ON e.user_id = u.id
         LEFT JOIN map_templates mt ON e.template_id = mt.id;

ALTER TABLE experiments
    ADD COLUMN IF NOT EXISTS extinguished_cells INTEGER NOT NULL DEFAULT 0;


ALTER TABLE experiments
    ADD COLUMN IF NOT EXISTS humidity VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    ADD COLUMN IF NOT EXISTS temperature VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    ADD COLUMN IF NOT EXISTS wind_speed INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS wind_direction VARCHAR(30) NOT NULL DEFAULT 'NORTH',
    ADD COLUMN IF NOT EXISTS variable_wind BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS ignition_row INTEGER NOT NULL DEFAULT 15,
    ADD COLUMN IF NOT EXISTS ignition_column INTEGER NOT NULL DEFAULT 15;
