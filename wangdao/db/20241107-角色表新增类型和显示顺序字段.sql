ALTER TABLE aimodel.sys_role ADD role_type tinyint(4) NULL COMMENT '角色类型(0-内置) 额外新增字段，相关信息需要补充';
ALTER TABLE aimodel.sys_role ADD role_order tinyint(4) DEFAULT 0 NULL COMMENT '显示顺序 数字低的优先显示(显示在前)';
