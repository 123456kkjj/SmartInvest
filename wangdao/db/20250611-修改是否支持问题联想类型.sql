alter table app_wd_config
    modify question_associate_flag bit(1) default b'0' not null comment '是否支持问题联想（0-否 1-是）';
