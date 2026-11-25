ALTER TABLE aimodel.sys_login_log ADD way tinyint(4) DEFAULT 1 NOT NULL COMMENT '登录方式 1-电脑 2-微信';
ALTER TABLE aimodel.sys_login_log ADD remark varchar(200) NULL COMMENT '备注';
