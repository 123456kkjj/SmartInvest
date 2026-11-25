ALTER TABLE aimodel.apply_user ADD apply_env tinyint(4) NULL COMMENT '申请环境：1为开发版；2为体验版；3为正式版;';
ALTER TABLE aimodel.apply_user CHANGE apply_env apply_env tinyint(4) NULL COMMENT '申请环境：1为开发版；2为体验版；3为正式版;' AFTER audit_status;
ALTER TABLE aimodel.apply_user ADD notice_flag tinyint(4) NULL COMMENT '是否通知 0-不通知，1-允许通知';
ALTER TABLE aimodel.apply_user CHANGE notice_flag notice_flag tinyint(4) NULL COMMENT '是否通知 0-不通知，1-允许通知' AFTER apply_env;
ALTER TABLE aimodel.apply_user ADD notice_result varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '通知结果';
ALTER TABLE aimodel.apply_user CHANGE notice_result notice_result varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '通知结果' AFTER notice_flag;
