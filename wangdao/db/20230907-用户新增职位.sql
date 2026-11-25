ALTER TABLE aimodel.sys_user ADD job varchar(100) NULL COMMENT '职位';
ALTER TABLE aimodel.sys_user CHANGE job job varchar(100) NULL COMMENT '职位' AFTER dept;
