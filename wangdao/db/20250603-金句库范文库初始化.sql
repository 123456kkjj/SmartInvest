CREATE TABLE `write_classification` (
                                        `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
                                        `parent_id` BIGINT(20) DEFAULT -1 COMMENT '父分类id，-1表示一级分类',
                                        `classification_name` VARCHAR(50) DEFAULT NULL COMMENT '分类名称',
                                        `classification_type` TINYINT(3) DEFAULT NULL COMMENT '分类类型（1-金句 2-范文）',
                                        `level` TINYINT(3) DEFAULT 1 COMMENT '层级',

    -- 公共字段
                                        `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
                                        `create_id` BIGINT(20) DEFAULT NULL COMMENT '创建人主键',
                                        `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                        `update_id` BIGINT(20) DEFAULT NULL COMMENT '更新人主键',
                                        `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

                                        PRIMARY KEY (`id`),

    -- 索引
                                        KEY `idx_parent_id` (`parent_id`),
                                        KEY `idx_classification_type` (`classification_type`),
                                        KEY `idx_level` (`level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='写作分类表';


create table sentence_classification_rel
(
    id                    bigint auto_increment comment '主键id'
        primary key,
    sub_classification_id bigint                             not null comment '二级分类id（对应write_classification表id）',
    sentence_id           bigint                             not null comment '金句id（对应write_sentence表id）',
    remark                varchar(255)                       null comment '备注',
    create_id             bigint                             null comment '创建人主键',
    create_time           datetime default CURRENT_TIMESTAMP null comment '创建时间',
    update_id             bigint                             null comment '更新人主键',
    update_time           datetime default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '金句-分类关联表' charset = utf8mb4;

create index idx_sentence_id
    on sentence_classification_rel (sentence_id);

create index idx_sub_classification_id
    on sentence_classification_rel (sub_classification_id);




create table write_sentence
(
    id               bigint auto_increment comment '主键id'
        primary key,
    sentence_content varchar(1000)                      not null comment '金句内容',
    sentence_scene   varchar(255)                       null comment '金句场景',
    leader_name      varchar(50)                        null comment '领导人姓名',
    remark           varchar(255)                       null comment '备注',
    create_id        bigint                             null comment '创建人主键',
    create_time      datetime default CURRENT_TIMESTAMP null comment '创建时间',
    update_id        bigint                             null comment '更新人主键',
    update_time      datetime default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '写作金句表' charset = utf8mb4;




create table write_article
(
    id                    bigint auto_increment comment '主键id'
        primary key,
    sub_classification_id bigint                             null comment '二级分类id（对应write_classification表id）',
    article_title         varchar(300)                       not null comment '范文标题',
    article_content       longtext                           not null comment '范文内容',
    remark                varchar(255)                       null comment '备注',
    create_id             bigint                             null comment '创建人主键',
    create_time           datetime default CURRENT_TIMESTAMP null comment '创建时间',
    update_id             bigint                             null comment '更新人主键',
    update_time           datetime default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '写作范文表' charset = utf8mb4;

create index idx_sub_classification_id
    on write_article (sub_classification_id);




create table user_favor_rel
(
    id                  bigint auto_increment comment '主键id'
        primary key,
    user_id             bigint                             not null comment '用户id',
    biz_id              bigint                             not null comment '业务id（收藏的金句或范文id）',
    classification_type tinyint(3)                         not null comment '分类类型（1-金句 2-范文）',
    remark              varchar(255)                       null comment '备注',
    create_id           bigint                             null comment '创建人主键',
    create_time         datetime default CURRENT_TIMESTAMP null comment '创建时间',
    update_id           bigint                             null comment '更新人主键',
    update_time         datetime default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间',
    constraint uk_user_biz_type
        unique (user_id, biz_id, classification_type)
)
    comment '用户收藏关联表' charset = utf8mb4;

create index idx_biz_id_type
    on user_favor_rel (biz_id, classification_type);

create index idx_user_id
    on user_favor_rel (user_id);


