alter table wd_config_info add `is_default` tinyint(4) NOT NULL DEFAULT '1' COMMENT '是否默认（0-否， 1-是）';

alter table wd_config_info add `name` varchar(255) NOT NULL COMMENT '应用名称';