create table write_doc
(
    id          bigint auto_increment comment 'id'
        primary key,
    title       varchar(100)                     not null comment '标题',
    content     longtext                         null comment '内容',
    summary     varchar(2000)                    null comment '摘要',
    outline     text                             null comment '大纲',
    scene       varchar(100)                     null comment '场景',
    keywords    varchar(100)                     null comment '关键词',
    words       int(10)  default 0               not null comment '字数',
    source      smallint default 1               not null comment '来源 1-生成,2-上传',
    create_id   bigint                           null comment '创建者',
    create_time datetime                         null comment '创建时间',
    update_id   bigint                           null comment '更新者',
    update_time datetime                         null comment '更新时间',
    remark      varchar(255) collate utf8mb4_bin null comment '备注'
)
    comment '写作文档' charset = utf8mb4;

