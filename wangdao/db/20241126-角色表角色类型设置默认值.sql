update sys_role set role_type = 1 where role_type is null;
alter table sys_role
    modify role_type tinyint default 1 not null comment '角色类型(0-内置 1-自定义) ';

