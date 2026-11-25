-- 20250707-ai助手新增文件id字段.sql
ALTER TABLE `write_chat` ADD COLUMN `file_id` BIGINT(20) NULL COMMENT '文件id' AFTER `answer`;
ALTER TABLE `write_template` ADD COLUMN `template_parse_content` TEXT NULL COMMENT '素材解析内容' AFTER `template_content`;
ALTER TABLE `write_template` DROP COLUMN `sub_classification_id`, DROP INDEX `idx_sub_classification_id`;

-- 20250708-文档对比表.sql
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


-- 20250711-新增文件解析表.sql
create table sys_file_parser
(
    id              bigint auto_increment comment 'id'
        primary key,
    file_id         bigint                           not null comment '文件ID',
    file_name       varchar(255)                     null comment '文件名称',
    task_id         varchar(100)                     not null comment '解析任务ID',
    task_type       smallint default 0               not null comment '任务类型 0-通用 1-素材',
    parser_status   smallint default 0               not null comment '解析状态 0-进行中 1-成功 2-失败',
    parser_code     smallint                         null comment '解析响应码',
    parser_msg      text                             null comment '解析消息',
    parser_progress double   default 0               not null comment '解析进度',
    md_content      longtext                         null comment 'markdown内容',
    html_content    longtext                         null comment 'html内容',
    detail_info     longtext                         null comment '内容详情',
    total_page      int      default 0               not null comment '总页数',
    resp_status     smallint                         null comment '请求响应码',
    resp_msg        varchar(512)                     null comment '请求响应消息',
    callback_code   smallint                         null comment '回调状态',
    callback_msg    varchar(512)                     null comment '回调消息',
    create_id       bigint                           null comment '创建者',
    create_time     datetime                         null comment '创建时间',
    update_id       bigint                           null comment '更新者',
    update_time     datetime                         null comment '更新时间',
    remark          varchar(255) collate utf8mb4_bin null comment '备注',
    constraint sys_file_parser_file_id_uindex
        unique (file_id) comment '文件唯一',
    constraint sys_file_parser_task_uindex
        unique (task_id, task_type)
)
    comment '文件解析表' charset = utf8mb4;



-- 20250714-模板分类关系表.sql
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

ALTER TABLE `write_template` ADD COLUMN `template_name` VARCHAR(100) NULL COMMENT '模板名称' AFTER `file_id`;

-- 20250715-素材库文件路径初始化.sql

-- 文件夹
UPDATE write_material t, write_material p
SET t.path = CONCAT(p.path, '/', t.file_name)
WHERE t.parent_id = p.id AND t.material_type = 1 and t.parent_id != -1;

-- 文件
UPDATE write_material t, write_material p
SET t.path = CONCAT(p.path, '/', t.file_name)
WHERE t.parent_id = p.id AND t.material_type = 2;


-- 20250717-文件预览pdf关系表.sql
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
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='文件-pdf文件关系表';


-- 系统配置表数据
delete from sys_config where 1=1;
INSERT INTO sys_config (param_code, param_value, param_type, status, create_id, create_time, update_id, update_time, version, remark) VALUES
('ai_write_summary_url', 'http://10.141.162.37:5040/abstract', 0, 0, 1, '2025-04-30 10:56:26', 1, '2025-07-14 14:26:15', null, '公文写作-摘要生成'),
('ai_write_outline_url', 'http://10.141.162.37:5040/outline', 0, 0, 1, '2025-04-30 10:57:14', 1, '2025-07-14 14:26:19', null, '公文写作-大纲生成'),
('ai_write_article_url', 'http://10.141.162.37:5040/writing', 0, 0, 1, '2025-04-30 10:57:59', 1, '2025-07-11 10:34:53', null, '公文写作-文章生成'),
('ai_write_modify_url', 'http://10.141.162.37:5040/modify', 0, 0, 1, '2025-04-30 10:58:34', 1, '2025-07-14 14:26:24', null, '公文写作-文章润色'),
('ai_write_words_url', 'http://10.141.162.37:5040/count_words', 0, 0, 1, '2025-05-07 15:44:59', 1, '2025-07-14 14:26:28', null, '公文写作-字数统计'),
('ai_write_file_upload_sync_url', 'http://10.141.162.37:8798/PDF-Parser', 0, 0, 1, '2025-06-09 14:40:33', 1, '2025-06-09 14:40:36', null, '公文写作-文档解析同步请求'),
('ai_write_proofread_url', 'http://10.141.162.37:5040/ai_check', 0, 0, 1, '2025-06-12 13:48:58', 1, '2025-07-14 14:26:35', null, '公文写作-文章校对'),
('ai_write_chat_url', 'http://10.141.162.37:5040/ai_chat', 0, 0, 1, '2025-06-12 13:49:33', 1, '2025-07-14 14:26:40', null, '公文写作-AI助手'),
('system_file_parser_url', 'http://10.141.162.37:8698/PDF-Parser', 0, 0, 1, '2025-06-16 16:04:03', 1, '2025-07-14 15:18:01', null, '系统-文件内容识别接口'),
('login_verify_type', '1', 1, 0, 1, '2025-06-17 13:59:54', 1, '2025-06-17 14:01:59', null, '登陆验证方式：0-验证码 1-滑动码	'),
('milvus_uri', 'http://100.100.33.22:30530', 0, 0, 1, '2025-06-27 16:06:32', 1, '2025-06-27 16:06:32', null, 'milvus数据库地址'),
('ai_write_compare_url', 'http://10.141.162.37:5040/ai_compare_test', 0, 0, 1, '2025-04-30 10:56:26', 1, '2025-07-11 09:30:19', null, '公文写作-文档对比'),
('ai_write_template_parsing_url', 'http://10.141.162.37:5040/template_parsing', 0, 0, 1, '2025-07-09 11:17:35', 1, '2025-07-14 14:27:01', null, '公文写作-素材模板解析'),
('ai_write_template_match_url', 'http://10.141.162.37:5040/writing_with_template_match', 0, 0, 1, '2025-07-09 11:18:50', 1, '2025-07-09 11:25:56', null, '公文写作-基于模板写作'),
('ai_write_keywords_generate_url', 'http://10.141.162.37:5040/keywords_generate', 0, 0, 1, '2025-07-09 11:19:22', 1, '2025-07-09 11:26:03', null, '公文写作-关键词生成'),
('system_parser_callback_url', 'http://10.62.25.2:30102/api/parser/callback', 0, 0, 1, '2025-07-09 16:50:42', 1, '2025-07-09 16:50:42', null, '系统-文件识别回调接口'),
('system_parser_async_url', 'http://10.141.162.37:8898/PDF-Parser', 0, 0, 1, '2025-07-10 08:44:01', 1, '2025-07-14 15:17:45', null, '系统-文件识别异步接口');


-- 菜单 可能需要对齐一下parent_id
INSERT INTO sys_menu (id, parent_id, name, url, permissions, type, icon, sort, status, create_id, create_time, update_id, update_time, version, remark, visible) VALUES
(56, 41, '分类管理', '/system/aiDocManage/categoryManage', null, 2, '', 5, 0, 1, '2025-07-16 13:27:02', 1, '2025-07-16 13:27:02', null, null, 1),
(55, 54, '新增对比', '/aiDoc/fileContrast/detail', null, 2, '', 1, 0, 1, '2025-07-04 14:55:40', 1, '2025-07-04 14:55:40', null, null, 0),
(54, 35, '文档对比', '/aiDoc/fileContrast/add', null, 2, 'menu-contrast', 2, 0, 1, '2025-07-03 09:31:07', 1, '2025-07-09 11:01:40', null, null, 1);

-- 字典
INSERT INTO sys_dict (id, dict_code, dict_name, item_name, item_value, order_num, remark, create_id, create_time, update_id, update_time, tenant_id) VALUES
(108, 'document_display_text', '公文展示标题', '文档', '文书', 1, null, 1, '2025-06-27 15:58:09', 1, '2025-07-22 09:13:43', 0);
