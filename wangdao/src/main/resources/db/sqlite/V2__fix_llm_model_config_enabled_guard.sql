-- 对齐 MySQL 的 llm_model_config 表结构：
-- MySQL 使用虚拟生成列 enabled_guard + 唯一索引，保证最多一条 enabled=1，
-- 同时允许多条 enabled=0。SQLite 原实现用部分唯一索引达到相同效果，
-- 但字段结构不一致；这里补齐生成列并恢复同语义的唯一索引。
ALTER TABLE llm_model_config
    ADD COLUMN enabled_guard INTEGER
        GENERATED ALWAYS AS (CASE WHEN enabled = 1 THEN 1 ELSE NULL END) VIRTUAL;

DROP INDEX IF EXISTS uk_llm_model_config_enabled;

CREATE UNIQUE INDEX IF NOT EXISTS uk_llm_model_config_enabled_guard
    ON llm_model_config (enabled_guard);
