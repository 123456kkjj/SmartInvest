create table write_proofread
(
    id          bigint auto_increment comment '主键id'
        primary key,
    name        varchar(50)                          not null comment '分类名称',
    type        tinyint(3) default 1                 not null comment '分类类型（0-普通 1-敏感）',
    keywords    varchar(200)                         null comment '关键词，多个用,分割',
    remark      varchar(255)                         null comment '备注',
    create_id   bigint                               null comment '创建人主键',
    create_time datetime   default CURRENT_TIMESTAMP not null comment '创建时间',
    update_id   bigint                               null comment '更新人主键',
    update_time datetime   default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '写作校对配置表' charset = utf8mb4;

