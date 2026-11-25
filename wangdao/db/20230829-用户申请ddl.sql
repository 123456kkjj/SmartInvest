DROP TABLE IF EXISTS `apply_user`;
-- 申请用户
CREATE TABLE `apply_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `account` varchar(50) DEFAULT NULL COMMENT '账号,如果没传,则填充手机号',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `company` varchar(100) DEFAULT NULL COMMENT '企业',
  `phone` varchar(100) DEFAULT NULL COMMENT '手机号',
  `job` varchar(100) DEFAULT NULL COMMENT '职位',
  `hierarchy` tinyint(3) unsigned NOT NULL DEFAULT '1' COMMENT '超级管理员 100：超级管理员 1普通用户',
  `apply_reason` varchar(100) DEFAULT NULL COMMENT '申请理由',
  `apply_assistant` varchar(255) DEFAULT NULL COMMENT '申请助手',
  `open_id` varchar(100) NOT NULL COMMENT '微信标识(微信id)',
  `audit_status` tinyint(4) NOT NULL DEFAULT '0' COMMENT '审核状态 0：待审核  1：审核通过 2：审核不通过',
  `enabled` tinyint(2) NOT NULL DEFAULT '0' COMMENT '是否有效 0:有效,其它为无效',
  `create_id` bigint(20) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint(20) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_create_time` (`create_time`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='申请用户';

ALTER TABLE aimodel.`chat_record`
ADD COLUMN `show` tinyint(4) NOT NULL DEFAULT '1' COMMENT '是否展示，1是，0否' AFTER `first`,
ADD COLUMN `answer_count` tinyint(4) NOT NULL DEFAULT '1' COMMENT '回答次数，默认1' AFTER `show`;

ALTER TABLE aimodel.`sys_user`
ADD COLUMN `passwd_plaintext` varchar(100) DEFAULT NULL COMMENT '密码明文' AFTER `password`;