-- Keep the SQLite column order identical to MySQL. SQLite cannot insert a column
-- in the middle of an existing table, so rebuild this small, FK-free table.
--
-- This also makes regenerated seed databases deterministic and prevents
-- enabled_guard from being appended at the end of SELECT * results.
CREATE TABLE llm_model_config_new (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    base_url TEXT NOT NULL,
    api_key TEXT NOT NULL,
    model TEXT NOT NULL,
    temperature NUMERIC,
    max_tokens INTEGER,
    extra TEXT,
    enabled INTEGER NOT NULL DEFAULT 0,
    enabled_guard INTEGER GENERATED ALWAYS AS (CASE WHEN enabled = 1 THEN 1 ELSE NULL END) VIRTUAL,
    create_id INTEGER,
    create_time TEXT,
    update_id INTEGER,
    update_time TEXT
);

INSERT INTO llm_model_config_new (
    id, name, base_url, api_key, model, temperature, max_tokens, extra,
    enabled, create_id, create_time, update_id, update_time
)
SELECT
    id, name, base_url, api_key, model, temperature, max_tokens, extra,
    enabled, create_id, create_time, update_id, update_time
FROM llm_model_config;

DROP TABLE llm_model_config;
ALTER TABLE llm_model_config_new RENAME TO llm_model_config;

CREATE UNIQUE INDEX llm_model_config_uk_llm_model_config_name
    ON llm_model_config (name);

CREATE UNIQUE INDEX uk_llm_model_config_enabled_guard
    ON llm_model_config (enabled_guard);
