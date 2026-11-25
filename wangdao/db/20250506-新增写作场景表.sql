create table write_scene
(
    id          bigint auto_increment comment 'id'
        primary key,
    category    varchar(100)                     not null comment '分类',
    types       varchar(500)                     not null comment '类型',
    create_id   bigint                           null comment '创建者',
    create_time datetime                         null comment '创建时间',
    update_id   bigint                           null comment '更新者',
    update_time datetime                         null comment '更新时间',
    remark      varchar(255) collate utf8mb4_bin null comment '备注'
)
    comment '写作场景' charset = utf8mb4;

