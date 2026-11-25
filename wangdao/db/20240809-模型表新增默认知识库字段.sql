alter table chat_model
    add default_library varchar(255) null comment '默认知识库' after stream_type;
