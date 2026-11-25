-- aimodel.wd_config_info definition

CREATE TABLE `wd_config_info` (
                                  `id` bigint(20) NOT NULL,
                                  `access_key` varchar(128) NOT NULL COMMENT '访问密钥',
                                  `secret_key` varchar(128) NOT NULL COMMENT '私密密钥',
                                  `appid` varchar(128) NOT NULL COMMENT 'APPID',
                                  `url` varchar(255) NOT NULL COMMENT '请求地址',
                                  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='悟道配置信息';


-- aimodel.wd_chat_info definition

CREATE TABLE `wd_chat_info` (
                                `id` bigint(20) NOT NULL COMMENT 'id',
                                `user_id` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户id',
                                `conversation_id` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '会话id',
                                `answer` text COLLATE utf8mb4_unicode_ci COMMENT '回答',
                                `question` text COLLATE utf8mb4_unicode_ci COMMENT '问题',
                                `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                `message_id` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '消息id',
                                PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='悟道会话详情信息';



-- aimodel.wd_config_info definition

CREATE TABLE `wd_config_info` (
                                  `id` bigint(20) NOT NULL,
                                  `access_key` varchar(128) NOT NULL COMMENT '访问密钥',
                                  `secret_key` varchar(128) NOT NULL COMMENT '私密密钥',
                                  `appid` varchar(128) NOT NULL COMMENT 'APPID',
                                  `url` varchar(255) NOT NULL COMMENT '请求地址',
                                  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='悟道配置信息';


-- aimodel.wd_conversation_info definition

CREATE TABLE `wd_conversation_info` (
                                        `id` bigint(20) NOT NULL COMMENT 'id',
                                        `conversation_id` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '会话id',
                                        `user_id` varchar(644) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户id',
                                        `name` text COLLATE utf8mb4_unicode_ci COMMENT '会话标题',
                                        `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                        `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                        `is_deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否删除（0-否 1-是）',
                                        PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='悟道会话信息';