alter table chat_model
    add think_flag tinyint default 0 null comment '联想标识 0-关闭 1-开启' after default_library;

alter table chat_model
    add think_head varchar(50) null comment '联想开始符' after think_flag;

alter table chat_model
    add think_tail varchar(50) null comment '联想结束符' after think_head;

update chat_model set think_flag = 0 where think_flag is null;

alter table chat_model
    modify think_flag tinyint default 0 not null comment '联想标识 0-关闭 1-开启';

