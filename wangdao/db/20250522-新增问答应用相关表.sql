create table app_recommend_question
(
    id          bigint auto_increment comment 'id'
        primary key,
    question    varchar(255)                       not null comment '问题',
    config_id   bigint                             null comment '应用配置ID',
    create_id   bigint                             not null,
    create_time datetime default CURRENT_TIMESTAMP null comment '创建时间',
    update_id   bigint                             null,
    update_time datetime default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '聊天应用推荐问题' charset = utf8mb4;


create table app_wd_config
(
    id                      bigint auto_increment comment 'id'
        primary key,
    app_name                varchar(255)                       not null comment '应用名称',
    app_desc                text                               null comment '应用描述',
    access_key              varchar(128)                       not null comment '访问密钥',
    secret_key              varchar(128)                       not null comment '私密密钥',
    appid                   varchar(128)                       not null comment 'APPID',
    server_url              varchar(255)                       not null comment '服务地址',
    default_key             bit      default b'0'              not null comment '是否默认（0-否， 1-是）',
    show_key                bit      default b'0'              not null comment '是否展示',
    show_icon               varchar(128)                       null comment '图标地址',
    order_num               int      default 0                 not null comment '序号',
    welcome                 text                               null comment '欢迎语',
    deep_think_flag         bit      default b'0'              not null comment '是否支持深度思考（0-否 1-是）',
    upload_file_flag        bit      default b'0'              not null comment '是否支持文件上传（0-否 1-是）',
    web_search_flag         tinyint  default 0                 not null comment '是否支持联网搜索（0-否 1-是）',
    web_search_url          varchar(255)                       null comment '联网搜索服务地址',
    question_associate_flag bit      default b'0'              not null comment '是否支持问题联想（0-否 1-是）',
    question_associate_url  varchar(255)                       null comment '问题联系服务地址',
    recommend_question_flag bit      default b'0'              not null comment '是否启用推荐问题',
    recommend_question_type tinyint  default 0                 not null comment '推荐问配置方式（0-无配置 1-调用悟道 2-本地配置 3-调用服务）',
    recommend_question_url  varchar(255)                       null comment '推荐问题服务地址',
    create_id               bigint                             not null,
    create_time             datetime default CURRENT_TIMESTAMP null comment '创建时间',
    update_id               bigint                             null,
    update_time             datetime default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '聊天应用悟道配置' charset = utf8mb4;

