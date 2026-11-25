alter table sys_user
    modify data_source tinyint(3) default 1 not null comment '数据来源 1-电脑 2-微信 3-COP 4-OA 5-中台';

alter table sys_user
    add tenant_id bigint null comment '租户ID' after data_identify;

update sys_user set tenant_id = 0 where tenant_id is null;

alter table sys_user
    modify tenant_id bigint default 0 not null comment '租户ID';