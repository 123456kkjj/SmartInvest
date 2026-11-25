alter table chat_record
    add feedback_source tinyint(1) default 1 null comment '评价来源：0PC端，1移动端' after feedback_content;

alter table chat_record
    add shield tinyint(1) default 0 null comment '0:未屏蔽, 1:已屏蔽' after feedback_source;

alter table chat_record
    add deal tinyint(1) default 0 null comment '0:未处理，1:已处理' after shield;

alter table chat_record
    add type smallint default 0 not null comment '类型 0-助手 1-模型' after model_id;

alter table chat_record
    add deep_search_flag bit default b'0' not null comment '是否深度搜索' after deal;

alter table chat_record
    add web_search_flag bit default b'0' not null comment '是否联网搜索' after deep_search_flag;

alter table chat_record
    add web_content longtext null comment '网页搜索内容' after web_search_flag;

alter table chat_record
    add file_upload_flag bit default b'0' not null comment '是否上传文件' after web_content;

alter table chat_record
    add file_content longtext null comment '文件内容' after file_upload_flag;

alter table chat_record
    add file_info text null comment '文件信息' after file_content;

