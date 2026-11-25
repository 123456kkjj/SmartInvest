-- aimodel.sys_file_info definition

CREATE TABLE `sys_file_info` (
                                 `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '文件主键',
                                 `oss_type` varchar(20) NOT NULL COMMENT '对象存储类型',
                                 `original_name` varchar(255) DEFAULT NULL COMMENT '文件原始名称',
                                 `base_name` varchar(255) DEFAULT NULL COMMENT '文件名称（去除分隔符和扩展名）',
                                 `extension` varchar(20) DEFAULT NULL COMMENT '拓展名',
                                 `content_length` bigint(20) DEFAULT NULL COMMENT '内容长度',
                                 `content_type` varchar(255) DEFAULT NULL COMMENT '内容类型',
                                 `s3_bucket_name` varchar(255) DEFAULT NULL COMMENT 'S3 桶名称',
                                 `s3_key` varchar(255) DEFAULT NULL COMMENT 'S3 文件 Key',
                                 `md5` varchar(32) DEFAULT NULL COMMENT '文件 MD5',
                                 `upload_id` varchar(100) DEFAULT NULL COMMENT '文件上传ID',
                                 `part_count` int(12) DEFAULT NULL COMMENT '分片数量',
                                 `file_status` tinyint(4) unsigned DEFAULT NULL COMMENT '文件状态',
                                 `create_id` bigint(20) unsigned NOT NULL COMMENT '创建人主键',
                                 `create_time` datetime NOT NULL COMMENT '创建时间',
                                 `update_id` bigint(20) unsigned DEFAULT NULL COMMENT '更新人主键',
                                 `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                                 PRIMARY KEY (`id`) USING BTREE,
                                 KEY `md5` (`md5`),
                                 KEY `name_md5` (`original_name`,`md5`)
) ENGINE=InnoDB AUTO_INCREMENT=13612 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;