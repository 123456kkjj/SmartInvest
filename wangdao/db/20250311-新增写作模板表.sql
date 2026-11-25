create table write_template
(
    id          bigint auto_increment comment 'id'
        primary key,
    title       varchar(100) not null comment '标题',
    theme       varchar(100) null comment '主题分类',
    content     longtext     not null comment '模板内容',
    create_id   bigint       null comment '创建者',
    create_time datetime     null comment '创建时间',
    update_id   bigint       null comment '更新者',
    update_time datetime     null comment '更新时间',
    remark      varchar(255) null comment '备注'
)
    comment '写作模板' charset = utf8mb4;

