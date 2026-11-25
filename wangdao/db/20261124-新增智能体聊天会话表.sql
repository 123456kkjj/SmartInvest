-- ============================================================
-- 智能体对话记忆: 会话表 + 消息表
-- 说明:
--   1) 会话与「用户 + 标书文档」绑定, 换文档即开启新会话(防串话);
--   2) tender_snapshot 为标书正文快照, 首轮/内容变化时写入, 后续轮直接复用,
--      避免每轮重复上送数万字正文;
--   3) 会话按 last_active_time 定期清理(默认保留 7 天, 见 agent.chat.retention-days)。
-- ============================================================

create table agent_conversation
(
    id               bigint auto_increment comment 'id'
        primary key,
    conversation_no  varchar(64)   not null comment '会话编号(前端 conversation_id)',
    user_id          varchar(64)   not null comment '调用方用户标识',
    doc_id           varchar(64)   null comment '绑定的标书文档ID',
    tender_snapshot  mediumtext    null comment '标书正文快照',
    tender_hash      char(32)      null comment '标书正文MD5(判断是否需要覆盖快照)',
    last_active_time datetime      not null comment '最后活跃时间(清理依据)',
    create_id        bigint        null comment '创建者',
    create_time      datetime      null comment '创建时间',
    update_id        bigint        null comment '更新者',
    update_time      datetime      null comment '更新时间',
    constraint uk_conversation_no
        unique (conversation_no),
    key idx_user_doc (user_id, doc_id),
    key idx_last_active (last_active_time)
)
    comment '智能体聊天会话' charset = utf8mb4;

create table agent_message
(
    id              bigint auto_increment comment 'id'
        primary key,
    conversation_no varchar(64)  not null comment '会话编号',
    role            varchar(16)  not null comment '角色: user / assistant',
    content         mediumtext   not null comment '消息内容',
    msg_order       int          not null comment '会话内顺序(从1递增)',
    create_id       bigint       null comment '创建者',
    create_time     datetime     null comment '创建时间',
    update_id       bigint       null comment '更新者',
    update_time     datetime     null comment '更新时间',
    key idx_conversation (conversation_no, msg_order)
)
    comment '智能体聊天消息' charset = utf8mb4;
