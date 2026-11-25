alter table chat_bot
    add tokenize_check_flag bit default b'0' not null comment '是否检查tokenize' after file_transfer_url;

alter table chat_bot
    add tokenize_check_url varchar(100) null comment 'tokenize检查地址' after tokenize_check_flag;

alter table chat_bot
    add tokenize_check_limit int null comment 'tokenize限制数量' after tokenize_check_url;

