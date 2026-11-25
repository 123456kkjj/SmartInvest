-- aimodel.chat_write definition

CREATE TABLE `chat_write` (
                              `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
                              `chat_no` varchar(100) NOT NULL COMMENT '流水号',
                              `write_article` longtext COMMENT '写作内容',
                              `write_text` text COMMENT '选定文本',
                              `write_id` varchar(100) DEFAULT NULL COMMENT '章节ID',
                              `write_type` varchar(100) NOT NULL COMMENT '写作类型',
                              `write_extras` varchar(200) DEFAULT NULL COMMENT '附加信息',
                              `write_response` longtext COMMENT '响应内容',
                              `write_flag` tinyint(3) NOT NULL DEFAULT '0' COMMENT '是否写入 0-否，1-是',
                              `create_id` bigint(20) DEFAULT NULL COMMENT '创建者',
                              `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                              `update_id` bigint(20) DEFAULT NULL COMMENT '更新者',
                              `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                              `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
                              PRIMARY KEY (`id`),
                              KEY `chat_write_chat_no_IDX` (`chat_no`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=12594 DEFAULT CHARSET=utf8mb4 COMMENT='问答写作表';