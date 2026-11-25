ALTER TABLE aimodel.`chat_model`
ADD COLUMN `evaluate_type` tinyint(4) NOT NULL DEFAULT '0' COMMENT '评价形式 0无评价,1点赞点踩评价,2星级评价' AFTER `keyword_domain`,
ADD COLUMN `show_wechat` tinyint(4) NOT NULL DEFAULT 1 COMMENT '微信端是否展示 0-否 1-是' AFTER `show_key`,
ADD COLUMN `wechat_icon` varchar(100) NULL COMMENT '小程序图标' AFTER `pic_name`,
ADD COLUMN `web_icon` varchar(100) NULL COMMENT '网页图标' AFTER `pic_name`;
