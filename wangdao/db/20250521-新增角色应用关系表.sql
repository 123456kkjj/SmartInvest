create table sys_role_app
(
    id          bigint auto_increment comment 'id'
        primary key,
    app_id      bigint            not null comment '应用主键',
    role_id     bigint            null comment '角色主键',
    app_type    tinyint default 1 not null comment '应用类型 1-悟道 2-助手 3-模型',
    create_id   bigint            null comment '创建者',
    create_time datetime          null comment '创建时间',
    update_id   bigint            null comment '更新者',
    update_time datetime          null comment '更新时间',
    remark      varchar(255)      null comment '备注'
)
    comment '角色应用关系' charset = utf8mb4;


-- 迁移role_bot表数据到role_app表，app_type设置为3
INSERT INTO sys_role_app (role_id, app_id, app_type, create_id, create_time, update_id, update_time)
SELECT role_id, bot_id, 3, create_id, create_time, update_id, update_time
FROM sys_role_bot;

-- 迁移role_assistant表数据到role_app表，app_type设置为2
INSERT INTO sys_role_app (role_id, app_id, app_type, create_id, create_time, update_id, update_time)
SELECT role_id, model_id, 2, create_id, create_time, update_id, update_time
FROM sys_role_model;