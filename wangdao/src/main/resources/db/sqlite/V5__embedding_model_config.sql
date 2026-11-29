-- 个人版通用 Embedding 模型配置（OpenAI 兼容 /v1/embeddings）
CREATE TABLE embedding_model_config (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    base_url TEXT NOT NULL,
    api_key TEXT NOT NULL,
    model TEXT NOT NULL,
    dimensions INTEGER,
    enabled INTEGER NOT NULL DEFAULT 0,
    create_id INTEGER,
    create_time TEXT,
    update_id INTEGER,
    update_time TEXT
);

CREATE UNIQUE INDEX uk_embedding_model_config_name
    ON embedding_model_config (name);

CREATE UNIQUE INDEX uk_embedding_model_config_enabled
    ON embedding_model_config (enabled) WHERE enabled = 1;
