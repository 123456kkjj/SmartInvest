create table write_chat
(
    id          bigint auto_increment comment 'id'
        primary key,
    doc_id      bigint                           not null comment '文档ID',
    chat_no     varchar(50)                      not null comment '流水号',
    type        smallint default 1               not null comment '聊天类型 1-写作AI助手',
    question    text                             not null comment '用户提问内容',
    answer      longtext                         null comment 'AI回答内容',
    reference   longtext                         null comment '文件内容',
    create_id   bigint                           null comment '创建者',
    create_time datetime                         null comment '创建时间',
    update_id   bigint                           null comment '更新者',
    update_time datetime                         null comment '更新时间',
    remark      varchar(255) collate utf8mb4_bin null comment '备注'
)
    comment '写作聊天记录' charset = utf8mb4;

