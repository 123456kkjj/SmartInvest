-- aimodel.wd_comment_info definition

CREATE TABLE `wd_comment_info` (
                                   `id` bigint(20) NOT NULL COMMENT 'id',
                                   `score` int(2) DEFAULT NULL COMMENT '评分（0-5）',
                                   `label` int(2) DEFAULT NULL COMMENT '标签（1-答非所问， 2没有帮助 3-不够全面 4-逻辑问题）',
                                   `feedback` text COMMENT '反馈',
                                   `message_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '消息id',
                                   `user_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户id',
                                   `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                   `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                   PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='悟道问答评论信息';

-- aimodel.wd_local_question_info definition

CREATE TABLE `wd_local_question_info` (
                                          `id` bigint(20) NOT NULL,
                                          `appid` varchar(128) NOT NULL COMMENT 'APPID',
                                          `question` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '问题',
                                          `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                          `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                          PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='悟道本地配置推荐问信息表';



-- wd_chat_info 增加字段
alter table wd_chat_info add `comment_type` int(2) DEFAULT NULL COMMENT '1-点赞 2-点踩';
alter table wd_chat_info add `reasoning_content` text COLLATE utf8mb4_unicode_ci COMMENT '深度思考内容';

-- wd_article_info 增加全文高亮字段信息
alter table wd_article_info add `document_location` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '全文高亮起止坐标';

-- wd_config_info 增加字段
ALTER TABLE aimodel_doc.wd_config_info ADD icon_url varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '图标地址';
ALTER TABLE aimodel_doc.wd_config_info ADD app_desc text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '应用描述';
ALTER TABLE aimodel_doc.wd_config_info ADD welcome_msg text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '欢迎语';
ALTER TABLE aimodel_doc.wd_config_info ADD is_deepthink tinyint(4) DEFAULT 0 NULL COMMENT '是否启用深度思考（0-否 1-是）';
ALTER TABLE aimodel_doc.wd_config_info ADD is_online_search tinyint(4) DEFAULT 0 NULL COMMENT '是否启用联网搜索（0-否 1-是）';
ALTER TABLE aimodel_doc.wd_config_info ADD is_upload_file tinyint(4) DEFAULT 0 NULL COMMENT '是否启用文件上传（0-否 1-是）';
ALTER TABLE aimodel_doc.wd_config_info ADD is_associate_search tinyint(4) DEFAULT 0 NULL COMMENT '是否启用联想搜索（0-否 1-是）';
ALTER TABLE aimodel_doc.wd_config_info ADD recommend_question_type tinyint(4) DEFAULT 0 NULL COMMENT '推荐问配置方式（0-无配置 1-调用悟道 2-本地配置 3-调用服务）';
ALTER TABLE aimodel_doc.wd_config_info ADD service_url varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '调用服务地址（推荐问配置为调用服务是有）';
