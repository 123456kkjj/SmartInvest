-- 建表
CREATE TABLE `write_doc_compare` (
                                     `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
                                     `title` varchar(512) NOT NULL COMMENT '标题',
                                     `source_id` bigint(20) DEFAULT NULL COMMENT '源文档id',
                                     `source_type` smallint(6) NOT NULL DEFAULT '0' COMMENT '文档分类 1-我的文档 2-素材库 3-范文库 4-本地上传',
                                     `target_id` bigint(20) DEFAULT NULL COMMENT '目标文档id',
                                     `target_type` smallint(6) NOT NULL DEFAULT '0' COMMENT '文档分类 1-我的文档 2-素材库 3-范文库 4-本地上传',
                                     `algo_result` json DEFAULT NULL COMMENT '算法结果',
                                     `create_id` bigint(20) DEFAULT NULL COMMENT '创建者',
                                     `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                                     `update_id` bigint(20) DEFAULT NULL COMMENT '更新者',
                                     `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                                     PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档对比';

-- 参数管理 文档对比地址
insert into `sys_config` (`param_code`, `param_value`, `param_type`, `status`, `create_id`, `create_time`, `update_id`, `update_time`, `version`, `remark`) values('ai_write_compare_url','http://10.62.32.26:5040/ai_compare_test','0','0','1','2025-04-30 10:56:26','1','2025-06-30 11:08:26',NULL,'公文写作-文档对比');
