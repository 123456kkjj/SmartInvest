-- aimodel.chat_library definition

CREATE TABLE `chat_library` (
                                `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
                                `model_id` bigint(20) NOT NULL COMMENT '模型主键',
                                `data_from` varchar(100) NOT NULL COMMENT '数据来源',
                                `data_category` varchar(100) NOT NULL COMMENT '数据类别',
                                `file_name` varchar(100) NOT NULL COMMENT '文件名称',
                                `file_url` varchar(500) NOT NULL COMMENT '文件地址',
                                `publish_org` varchar(100) DEFAULT NULL COMMENT '发布单位',
                                `publish_date` datetime DEFAULT NULL COMMENT '发布日期',
                                `create_id` bigint(20) DEFAULT NULL COMMENT '创建者',
                                `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                                `update_id` bigint(20) DEFAULT NULL COMMENT '更新者',
                                `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                                `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
                                PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COMMENT='问答知识库';