create table chat_bot
(
    id                 bigint auto_increment comment 'id'
        primary key,
    model_type         smallint                         not null comment '模型类型',
    model_name         varchar(100)                     not null comment '模型名称',
    model_code         varchar(100)                     null comment '模型编码',
    model_desc         text                             null comment '模型描述',
    welcome            varchar(200)                     null comment '欢迎语',
    default_key        bit      default b'0'            not null comment '是否默认模型',
    show_key           bit      default b'1'            not null comment '是否展示 0否 1是',
    order_num          smallint default 1               not null comment '排序号',
    question_url       varchar(100)                     null comment '问题请求地址',
    deep_think_flag    bit      default b'0'            not null comment '是否支持深度思考',
    deep_think_url     varchar(100)                     null comment '深度思考地址',
    web_search_flag    bit      default b'0'            not null comment '是否支持联网搜索',
    web_search_url     varchar(100)                     null comment '联网搜索地址',
    file_transfer_flag bit      default b'0'            not null comment '是否支持文件解析',
    file_transfer_url  varchar(100)                     null comment '文件解析地址',
    show_icon          varchar(100)                     null comment '网页图标',
    stream_type        tinyint  default 0               not null comment '推流方式 0-不推流，1-增量 2-全量',
    think_flag         bit      default b'0'            not null comment '联想标识 0-关闭 1-开启',
    think_head         varchar(50)                      null comment '联想开始符',
    think_tail         varchar(50)                      null comment '联想结束符',
    create_id          bigint                           null comment '创建者',
    create_time        datetime                         null comment '创建时间',
    update_id          bigint                           null comment '更新者',
    update_time        datetime                         null comment '更新时间',
    remark             varchar(255) collate utf8mb4_bin null comment '备注'
)
    comment '问答模型表' charset = utf8mb4;

