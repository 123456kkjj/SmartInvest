CREATE TABLE `file_pdf_rel` (
                                `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
                                `original_file_id` bigint(20) DEFAULT NULL COMMENT '原始文件id',
                                `pdf_file_id` bigint(20) DEFAULT NULL COMMENT '转换后的pdf文件id',
                                `remark` varchar(255) DEFAULT NULL COMMENT '备注',
                                `create_id` bigint(20) DEFAULT NULL COMMENT '创建人主键',
                                `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                                `update_id` bigint(20) DEFAULT NULL COMMENT '更新人主键',
                                `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                                PRIMARY KEY (`id`),
                                KEY `idx_original_file_id` (`original_file_id`),
                                KEY `idx_pdf_file_id` (`pdf_file_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='文件-pdf文件关系表'
