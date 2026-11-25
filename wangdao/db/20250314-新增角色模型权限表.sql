create table sys_role_bot
(
    id          bigint auto_increment comment 'id' primary key,
    bot_id    bigint                           not null comment '模型主键',
    role_id     bigint                           null comment '角色主键',
    create_id   bigint                           null comment '创建者',
    create_time datetime                         null comment '创建时间',
    update_id   bigint                           null comment '更新者',
    update_time datetime                         null comment '更新时间',
    remark      varchar(255) null comment '备注'
)
    comment '角色模型关系' charset = utf8mb4;
