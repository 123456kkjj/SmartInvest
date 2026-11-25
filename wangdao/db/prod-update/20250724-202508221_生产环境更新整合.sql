-- 20250725-更改模板内容字段长度
ALTER TABLE `write_template` CHANGE `template_content` `template_content` LONGTEXT NULL COMMENT '解析内容', CHANGE `template_parse_content` `template_parse_content` LONGTEXT NULL COMMENT '素材解析内容';

-- 20250805-修改写作校对表字段长度
alter table write_proofread
    modify keywords text null comment '关键词，多个用,分割';

-- 20250818-我的文档新增字段
alter table write_doc
    add reason text null comment '发文背景' after source;

alter table write_doc
    add matter text null comment '发文事项' after reason;

alter table write_doc
    add template_id bigint null comment '选择模板' after matter;

alter table write_doc
    add reference text null comment '参考文档' after template_id;

-- 20250819-系统配置增加数据
INSERT INTO `sys_config` (`param_code`, `param_value`, `param_type`, `status`, `create_id`, `create_time`, `update_id`, `update_time`, `version`, `remark`) VALUES ( 'ai_doc_parse_mode', 'prod', '0', '0', '1', '2025-08-19 08:51:05', '1', '2025-08-19 08:51:05', NULL, '文档解析模式');
INSERT INTO `sys_config` (`param_code`, `param_value`, `param_type`, `status`, `create_id`, `create_time`, `update_id`, `update_time`, `version`, `remark`) VALUES ( 'ai_write_sentence_merge', 'http://10.62.32.26:5047/making_revisions_with_quotation', '0', '0', '1', '2025-08-19 08:51:05', '1', '2025-08-19 08:51:05', NULL, '公文写作-金句灵感融合接口');