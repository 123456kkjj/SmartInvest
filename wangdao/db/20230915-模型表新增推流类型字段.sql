ALTER TABLE aimodel.chat_model ADD stream_type tinyint(4) DEFAULT 0 NOT NULL COMMENT '推流方式 0-不推流，1-增量，2-全量';
ALTER TABLE aimodel.chat_model CHANGE stream_type stream_type tinyint(4) DEFAULT 0 NOT NULL COMMENT '推流方式 0-不推流，1-增量，2-全量' AFTER wechat_icon;
