-- aimodel.chat_doc definition

CREATE TABLE `chat_doc` (
                            `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
                            `model_id` bigint(20) NOT NULL COMMENT '模型主键',
                            `chat_id` bigint(20) DEFAULT NULL COMMENT '问答记录主键',
                            `chat_no` varchar(100) NOT NULL COMMENT '流水号',
                            `title` varchar(100) NOT NULL COMMENT '标题',
                            `summary` varchar(500) NOT NULL COMMENT '摘要',
                            `outline` text COMMENT '大纲',
                            `content` longtext COMMENT '内容',
                            `create_id` bigint(20) DEFAULT NULL COMMENT '创建者',
                            `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                            `update_id` bigint(20) DEFAULT NULL COMMENT '更新者',
                            `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                            `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
                            PRIMARY KEY (`id`),
                            UNIQUE KEY `chat_doc_chat_no_IDX` (`chat_no`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COMMENT='问答文档';