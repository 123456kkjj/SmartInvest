alter table chat_bot
    add prompt_generate_flag bit default b'0' not null comment '是否拼装prompt' after tokenize_check_limit;

alter table chat_bot
    add prompt_generate_url varchar(100) null comment 'prompt生成地址' after prompt_generate_flag;

alter table chat_record
    add prompt_content longtext null comment 'prompt内容' after file_info;
