alter table chat_model
    add assistant_type smallint not null default 1 comment '助手类型【1-独立应用 2-合集 3-子集】' after model_type;
alter table chat_model
    add parent_id bigint null comment '父集合主键ID' after assistant_type;

