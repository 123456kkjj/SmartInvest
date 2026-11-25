alter table chat_model
    add start_button bit default b'0' not null comment '是否开屏发送推荐按钮' after think_tail;

