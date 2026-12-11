
-- Начальные типы местности
INSERT INTO terrain_types
(code, name, burnable, spread_coefficient)
VALUES
    ('CONIFEROUS_FOREST', 'Хвойный лес', TRUE, 1.2),
    ('DECIDUOUS_FOREST', 'Лиственный лес', TRUE, 0.8),
    ('MIXED_FOREST', 'Смешанный лес', TRUE, 1.0),
    ('CLEARING', 'Поляна', FALSE, 0.0),
    ('SWAMP', 'Болото', TRUE, 0.3),
    ('WATER', 'Вода', FALSE, 0.0)
    ON CONFLICT (code) DO NOTHING;

-- Четыре шаблона карт
INSERT INTO map_templates (name, description)
SELECT v.name, v.description
FROM (VALUES
          ('Сосновый бор',
           'Преимущественно хвойный лес с небольшой поляной.'),
          ('Смешанный лес с поляной',
           'Смешанная растительность и открытая поляна в центре.'),
          ('Болотистый участок',
           'Лесной участок с болотами и водными преградами.'),
          ('Горный лес',
           'Преимущественно хвойный лес с участками лиственной растительности.')
     ) AS v(name, description)
WHERE NOT EXISTS (
    SELECT 1 FROM map_templates mt WHERE mt.name = v.name
);

-- Заполнение карт клетками 30 на 30
INSERT INTO template_cells
(template_id, row_index, column_index, terrain_type)
SELECT
    mt.id,
    r.row_index,
    c.column_index,
    CASE
        -- Сосновый бор
        WHEN mt.name = 'Сосновый бор' THEN
            CASE
                WHEN r.row_index BETWEEN 12 AND 17
                    AND c.column_index BETWEEN 12 AND 17
                    THEN 'CLEARING'
                WHEN (r.row_index + c.column_index) % 17 = 0
                    THEN 'DECIDUOUS_FOREST'
                ELSE 'CONIFEROUS_FOREST'
                END

        -- Смешанный лес с поляной
        WHEN mt.name = 'Смешанный лес с поляной' THEN
            CASE
                WHEN r.row_index BETWEEN 10 AND 19
                    AND c.column_index BETWEEN 10 AND 19
                    THEN 'CLEARING'
                WHEN (r.row_index + c.column_index) % 2 = 0
                    THEN 'MIXED_FOREST'
                ELSE 'DECIDUOUS_FOREST'
                END

        -- Болотистый участок
        WHEN mt.name = 'Болотистый участок' THEN
            CASE
                WHEN r.row_index BETWEEN 12 AND 17
                    AND c.column_index BETWEEN 5 AND 24
                    THEN 'WATER'
                WHEN (r.row_index + c.column_index) % 4 = 0
                    THEN 'SWAMP'
                WHEN (r.row_index + c.column_index) % 3 = 0
                    THEN 'CLEARING'
                ELSE 'MIXED_FOREST'
                END

        -- Горный лес
        WHEN mt.name = 'Горный лес' THEN
            CASE
                WHEN r.row_index BETWEEN 13 AND 15
                    AND c.column_index BETWEEN 13 AND 16
                    THEN 'CLEARING'
                WHEN (r.row_index * 2 + c.column_index) % 5 = 0
                    THEN 'DECIDUOUS_FOREST'
                ELSE 'CONIFEROUS_FOREST'
                END
        END
FROM map_templates mt
         CROSS JOIN generate_series(0, 29) AS r(row_index)
         CROSS JOIN generate_series(0, 29) AS c(column_index)
WHERE mt.name IN (
                  'Сосновый бор',
                  'Смешанный лес с поляной',
                  'Болотистый участок',
                  'Горный лес'
    )
    ON CONFLICT (template_id, row_index, column_index) DO NOTHING;
