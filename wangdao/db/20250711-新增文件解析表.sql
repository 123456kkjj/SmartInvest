create table sys_file_parser
(
    id              bigint auto_increment comment 'id'
        primary key,
    file_id         bigint                           not null comment '文件ID',
    file_name       varchar(255)                     null comment '文件名称',
    task_id         varchar(100)                     not null comment '解析任务ID',
    task_type       smallint default 0               not null comment '任务类型 0-通用 1-素材',
    parser_status   smallint default 0               not null comment '解析状态 0-进行中 1-成功 2-失败',
    parser_code     smallint                         null comment '解析响应码',
    parser_msg      text                             null comment '解析消息',
    parser_progress double   default 0               not null comment '解析进度',
    md_content      longtext                         null comment 'markdown内容',
    html_content    longtext                         null comment 'html内容',
    detail_info     longtext                         null comment '内容详情',
    total_page      int      default 0               not null comment '总页数',
    resp_status     smallint                         null comment '请求响应码',
    resp_msg        varchar(512)                     null comment '请求响应消息',
    callback_code   smallint                         null comment '回调状态',
    callback_msg    varchar(512)                     null comment '回调消息',
    create_id       bigint                           null comment '创建者',
    create_time     datetime                         null comment '创建时间',
    update_id       bigint                           null comment '更新者',
    update_time     datetime                         null comment '更新时间',
    remark          varchar(255) collate utf8mb4_bin null comment '备注',
    constraint sys_file_parser_file_id_uindex
        unique (file_id) comment '文件唯一',
    constraint sys_file_parser_task_uindex
        unique (task_id, task_type)
)
    comment '文件解析表' charset = utf8mb4;

