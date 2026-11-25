alter table chat_bot
    add text_check_flag bit default b'0' not null comment '是否进行文本检测' after think_tail;

