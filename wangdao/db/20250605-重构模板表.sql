drop table write_template;
CREATE TABLE `write_template` (
                                  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
                                  `sub_classification_id` bigint(20) DEFAULT NULL COMMENT '二级分类id（对应write_classification表id）',
                                  `file_id` bigint(20) DEFAULT NULL COMMENT '文件id',
                                  `template_content` text COMMENT '解析内容',
                                  `preview_pic_url` varchar(500) DEFAULT NULL COMMENT '预览图片url',
                                  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
                                  `create_id` bigint(20) DEFAULT NULL COMMENT '创建人主键',
                                  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                                  `update_id` bigint(20) DEFAULT NULL COMMENT '更新人主键',
                                  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                                  PRIMARY KEY (`id`),
                                  KEY `idx_sub_classification_id` (`sub_classification_id`),
                                  KEY `idx_file_id` (`file_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='写作模板表'