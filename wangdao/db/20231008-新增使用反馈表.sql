-- aimodel.usage_feedback definition

CREATE TABLE `usage_feedback` (
                                  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
                                  `data_type` tinyint(4) NOT NULL DEFAULT '0' COMMENT '反馈类型 1-故障 2-建议 3-投诉',
                                  `data_content` text NOT NULL COMMENT '反馈内容',
                                  `data_source` tinyint(4) NOT NULL COMMENT '反馈来源 1-pc 2-微信',
                                  `contact_way` varchar(100) DEFAULT NULL COMMENT '联系方式',
                                  `handle_result` tinyint(4) NOT NULL DEFAULT '0' COMMENT '处理结果 0-未处理 1-已处理',
                                  `create_id` bigint(20) DEFAULT NULL COMMENT '创建者',
                                  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                                  `update_id` bigint(20) DEFAULT NULL COMMENT '更新者',
                                  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                                  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
                                  PRIMARY KEY (`id`) USING BTREE,
                                  KEY `idx_create_time` (`create_time`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=62 DEFAULT CHARSET=utf8mb4 COMMENT='使用反馈表';