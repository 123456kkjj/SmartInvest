CREATE TABLE `template_classification_rel` (
                                               `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
                                               `sub_classification_id` BIGINT(20) NOT NULL COMMENT '二级分类id（对应write_classification表id）',
                                               `template_id` BIGINT(20) NOT NULL COMMENT '模板id（对应write_template表id）',
                                               `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
                                               `create_id` BIGINT(20) DEFAULT NULL COMMENT '创建人主键',
                                               `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                               `update_id` BIGINT(20) DEFAULT NULL COMMENT '更新人主键',
                                               `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                               PRIMARY KEY (`id`),
                                               KEY `idx_template_id` (`template_id`),
                                               KEY `idx_sub_classification_id` (`sub_classification_id`)
) ENGINE=INNODB AUTO_INCREMENT=48744 DEFAULT CHARSET=utf8mb4 COMMENT='模板-分类关联表';



ALTER TABLE `aimodel_doc`.`write_template` ADD COLUMN `template_name` VARCHAR(100) NULL COMMENT '模板名称' AFTER `file_id`;
ALTER TABLE `aimodel_doc`.`write_template` DROP COLUMN `sub_classification_id`, DROP INDEX `idx_sub_classification_id`;



