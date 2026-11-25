ALTER TABLE aimodel.sys_user ADD data_source tinyint(3) DEFAULT 1 NOT NULL COMMENT '数据来源 1-电脑 2-微信 3-门户';
ALTER TABLE aimodel.sys_user ADD data_identify varchar(50) NOT NULL COMMENT '数据标识 微信id或门户标识';
