create table if not exists aimodel.sys_role_model
(
    id          bigint auto_increment comment 'id'
        primary key,
    model_id    bigint                           not null comment '助手主键',
    role_id     bigint                           null comment '角色主键',
    create_id   bigint                           null comment '创建者',
    create_time datetime                         null comment '创建时间',
    update_id   bigint                           null comment '更新者',
    update_time datetime                         null comment '更新时间',
    remark      varchar(255) collate utf8mb4_bin null comment '备注'
)
    comment '角色助手关系' charset = utf8mb4;