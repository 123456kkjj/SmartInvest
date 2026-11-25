create table app_wd_comment_info
(
    id              bigint auto_increment comment 'id'
        primary key,
    comment_type    int(2)                                 null comment '1-点赞 2-点踩',
    score           int(2)   default 5                     null comment '评分（0-5）',
    label           int(2)                                 null comment '标签（1-答非所问， 2没有帮助 3-不够全面 4-逻辑问题）',
    feedback        text                                   null comment '反馈内容',
    conversation_id varchar(64)                            null comment '会话ID',
    message_id      varchar(64) collate utf8mb4_unicode_ci null comment '消息id',
    config_id       bigint                                 null comment '应用配置ID',
    create_id       bigint                                 not null,
    create_time     datetime default CURRENT_TIMESTAMP     null comment '创建时间',
    update_id       bigint                                 null,
    update_time     datetime default CURRENT_TIMESTAMP     null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '聊天应用问答反馈信息' charset = utf8mb4;

