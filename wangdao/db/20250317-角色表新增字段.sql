alter table sys_role
    add default_flag bit default b'0' not null comment '是否默认角色';

