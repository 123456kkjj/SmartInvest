
CREATE TABLE `write_material` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `parent_id` bigint(20) NOT NULL COMMENT '上级id(-1为根目录)',
  `material_type` tinyint(4) DEFAULT '1' COMMENT '素材类型（1:文件夹,2:文件）',
  `material_status` tinyint(4) DEFAULT NULL COMMENT '状态(1:解析中、2:失败 3:已完成)',
  `file_name` varchar(200) DEFAULT NULL COMMENT '文件名称',
  `file_id` bigint(20) DEFAULT NULL COMMENT '文件id',
  `path` varchar(1200) DEFAULT NULL COMMENT '路径',
  `label_name` varchar(2000) DEFAULT NULL COMMENT '标签',
  `parent_folder_ids` varchar(2000) DEFAULT NULL COMMENT '各级父文件夹ID以及当前文件夹id（以逗号隔开）',
  `url` varchar(1024) DEFAULT NULL COMMENT '文件url',
  `material_size` bigint(20) DEFAULT NULL COMMENT '文件大小',
  `material_content` longtext COMMENT '文件内容',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_id` bigint(20) NOT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_id` bigint(20) DEFAULT NULL,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='素材库表';

