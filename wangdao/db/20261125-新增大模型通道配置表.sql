-- ============================================================
-- 智能体大模型通道配置
-- 1) api_key 使用 AES 加密后存储，接口仅返回脱敏值；
-- 2) enabled_guard 为生成列，利用唯一索引保证全表最多一条启用配置；
-- 3) 无启用配置时，智能体自动回退 application-*.yml 的 agent.llm 全局配置。
-- ============================================================

CREATE TABLE IF NOT EXISTS llm_model_config
(
    id             bigint AUTO_INCREMENT COMMENT '主键' PRIMARY KEY,
    name           varchar(100)  NOT NULL COMMENT '配置名称',
    base_url       varchar(500)  NOT NULL COMMENT 'OpenAI兼容接口地址',
    api_key        varchar(1024) NOT NULL COMMENT 'API Key(AES加密)',
    model          varchar(200)  NOT NULL COMMENT '模型名',
    temperature    decimal(3, 2) NULL COMMENT '温度(0-2)',
    max_tokens     int           NULL COMMENT '最大生成token数',
    extra          text          NULL COMMENT '其他透传参数(JSON)',
    enabled        tinyint(1)    NOT NULL DEFAULT 0 COMMENT '是否启用: 0否 1是',
    enabled_guard  tinyint GENERATED ALWAYS AS (IF(enabled = 1, 1, NULL)) VIRTUAL COMMENT '启用唯一约束辅助列',
    create_id      bigint        NULL COMMENT '创建者',
    create_time    datetime      NULL COMMENT '创建时间',
    update_id      bigint        NULL COMMENT '更新者',
    update_time    datetime      NULL COMMENT '更新时间',
    CONSTRAINT uk_llm_model_config_name UNIQUE (name),
    CONSTRAINT uk_llm_model_config_enabled UNIQUE (enabled_guard)
) COMMENT '智能体大模型通道配置' CHARSET = utf8mb4;

-- 系统管理 > 模型配置（可重复执行）
SET @system_menu_id = (SELECT id FROM sys_menu WHERE url = '/system' ORDER BY id LIMIT 1);
INSERT INTO sys_menu (parent_id, name, url, permissions, type, icon, sort, status,
                      create_id, create_time, update_id, update_time, visible)
SELECT COALESCE(@system_menu_id, 0), '模型配置', '/system/llmModelConfig', NULL, 2, 'Connection', 7, 0,
       1, NOW(), 1, NOW(), 1
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE url = '/system/llmModelConfig');

SET @llm_model_menu_id = (SELECT id FROM sys_menu WHERE url = '/system/llmModelConfig' ORDER BY id LIMIT 1);
INSERT INTO sys_role_menu (role_id, menu_id, create_id, create_time)
SELECT r.id, @llm_model_menu_id, 1, NOW()
FROM sys_role r
WHERE r.code = 'admin_role'
  AND @llm_model_menu_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM sys_role_menu rm WHERE rm.role_id = r.id AND rm.menu_id = @llm_model_menu_id
);
