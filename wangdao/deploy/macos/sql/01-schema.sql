
/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
DROP TABLE IF EXISTS `agent_conversation`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `agent_conversation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `conversation_no` varchar(64) NOT NULL COMMENT '会话编号(前端 conversation_id)',
  `user_id` varchar(64) NOT NULL COMMENT '调用方用户标识',
  `doc_id` varchar(64) DEFAULT NULL COMMENT '绑定的标书文档ID',
  `tender_snapshot` mediumtext COMMENT '标书正文快照',
  `tender_hash` char(32) DEFAULT NULL COMMENT '标书正文MD5(判断是否需要覆盖快照)',
  `last_active_time` datetime NOT NULL COMMENT '最后活跃时间(清理依据)',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_conversation_no` (`conversation_no`),
  KEY `idx_user_doc` (`user_id`,`doc_id`),
  KEY `idx_last_active` (`last_active_time`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='智能体聊天会话';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `agent_message`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `agent_message` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `conversation_no` varchar(64) NOT NULL COMMENT '会话编号',
  `role` varchar(16) NOT NULL COMMENT '角色: user / assistant',
  `content` mediumtext NOT NULL COMMENT '消息内容',
  `msg_order` int NOT NULL COMMENT '会话内顺序(从1递增)',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_conversation` (`conversation_no`,`msg_order`)
) ENGINE=InnoDB AUTO_INCREMENT=35 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='智能体聊天消息';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `app_recommend_question`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `app_recommend_question` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `question` varchar(255) NOT NULL COMMENT '问题',
  `config_id` bigint DEFAULT NULL COMMENT '应用配置ID',
  `create_id` bigint NOT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='聊天应用推荐问题';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `app_wd_comment_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `app_wd_comment_info` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `comment_type` int DEFAULT NULL COMMENT '1-点赞 2-点踩',
  `score` int DEFAULT '5' COMMENT '评分（0-5）',
  `label` int DEFAULT NULL COMMENT '标签（1-答非所问， 2没有帮助 3-不够全面 4-逻辑问题）',
  `feedback` text COMMENT '反馈内容',
  `conversation_id` varchar(64) DEFAULT NULL COMMENT '会话ID',
  `message_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '消息id',
  `config_id` bigint DEFAULT NULL COMMENT '应用配置ID',
  `create_id` bigint NOT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='聊天应用问答反馈信息';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `app_wd_config`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `app_wd_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `app_name` varchar(255) NOT NULL COMMENT '应用名称',
  `app_desc` text COMMENT '应用描述',
  `access_key` varchar(128) NOT NULL COMMENT '访问密钥',
  `secret_key` varchar(128) NOT NULL COMMENT '私密密钥',
  `appid` varchar(128) NOT NULL COMMENT 'APPID',
  `server_url` varchar(255) NOT NULL COMMENT '服务地址',
  `default_key` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否默认（0-否， 1-是）',
  `show_key` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否展示',
  `show_icon` varchar(128) DEFAULT NULL COMMENT '图标地址',
  `order_num` int NOT NULL DEFAULT '0' COMMENT '序号',
  `welcome` text COMMENT '欢迎语',
  `deep_think_flag` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否支持深度思考（0-否 1-是）',
  `upload_file_flag` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否支持文件上传（0-否 1-是）',
  `web_search_flag` tinyint NOT NULL DEFAULT '0' COMMENT '是否支持联网搜索（0-否 1-是）',
  `web_search_url` varchar(255) DEFAULT NULL COMMENT '联网搜索服务地址',
  `question_associate_flag` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否支持问题联想（0-否 1-是）',
  `question_associate_url` varchar(255) DEFAULT NULL COMMENT '问题联系服务地址',
  `recommend_question_flag` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否启用推荐问题',
  `recommend_question_type` tinyint NOT NULL DEFAULT '0' COMMENT '推荐问配置方式（0-无配置 1-调用悟道 2-本地配置 3-调用服务）',
  `recommend_question_url` varchar(255) DEFAULT NULL COMMENT '推荐问题服务地址',
  `create_id` bigint NOT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='聊天应用悟道配置';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `apply_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `apply_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `account` varchar(50) DEFAULT NULL COMMENT '账号,如果没传,则填充手机号',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `company` varchar(100) DEFAULT NULL COMMENT '企业',
  `phone` varchar(100) DEFAULT NULL COMMENT '手机号',
  `job` varchar(100) DEFAULT NULL COMMENT '职位',
  `hierarchy` tinyint unsigned NOT NULL DEFAULT '1' COMMENT '超级管理员 100：超级管理员 1普通用户',
  `apply_reason` varchar(100) DEFAULT NULL COMMENT '申请理由',
  `apply_assistant` varchar(255) DEFAULT NULL COMMENT '申请助手',
  `open_id` varchar(100) NOT NULL COMMENT '微信标识(微信id)',
  `audit_status` tinyint NOT NULL DEFAULT '0' COMMENT '审核状态 0：待审核  1：审核通过 2：审核不通过',
  `apply_env` tinyint DEFAULT NULL COMMENT '申请环境：1为开发版；2为体验版；3为正式版;',
  `notice_flag` tinyint DEFAULT NULL COMMENT '是否通知 0-不通知，1-允许通知',
  `notice_result` varchar(500) DEFAULT NULL COMMENT '通知结果',
  `enabled` tinyint NOT NULL DEFAULT '0' COMMENT '是否有效 0:有效,其它为无效',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_create_time` (`create_time`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=121 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='申请用户';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `chat_auth`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chat_auth` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `model_id` bigint NOT NULL COMMENT '模型主键',
  `user_id` bigint NOT NULL COMMENT '用户主键',
  `role_id` bigint DEFAULT NULL COMMENT '角色主键',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=45286 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='问答权限表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `chat_bot`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chat_bot` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `model_type` smallint NOT NULL COMMENT '模型类型',
  `model_name` varchar(100) NOT NULL COMMENT '模型名称',
  `model_code` varchar(100) DEFAULT NULL COMMENT '模型编码',
  `model_desc` text COMMENT '模型描述',
  `welcome` varchar(200) DEFAULT NULL COMMENT '欢迎语',
  `default_key` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否默认模型',
  `show_key` bit(1) NOT NULL DEFAULT b'1' COMMENT '是否展示 0否 1是',
  `order_num` smallint NOT NULL DEFAULT '1' COMMENT '排序号',
  `question_url` varchar(100) DEFAULT NULL COMMENT '问题请求地址',
  `deep_think_flag` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否支持深度思考',
  `deep_think_url` varchar(100) DEFAULT NULL COMMENT '深度思考地址',
  `web_search_flag` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否支持联网搜索',
  `web_search_url` varchar(100) DEFAULT NULL COMMENT '联网搜索地址',
  `file_transfer_flag` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否支持文件解析',
  `file_transfer_url` varchar(100) DEFAULT NULL COMMENT '文件解析地址',
  `tokenize_check_flag` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否检查tokenize',
  `tokenize_check_url` varchar(100) DEFAULT NULL COMMENT 'tokenize检查地址',
  `tokenize_check_limit` int DEFAULT NULL COMMENT 'tokenize限制数量',
  `prompt_generate_flag` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否拼装prompt',
  `prompt_generate_url` varchar(100) DEFAULT NULL COMMENT 'prompt生成地址',
  `show_icon` varchar(100) DEFAULT NULL COMMENT '网页图标',
  `stream_type` tinyint NOT NULL DEFAULT '0' COMMENT '推流方式 0-不推流，1-增量 2-全量',
  `think_flag` bit(1) NOT NULL DEFAULT b'0' COMMENT '联想标识 0-关闭 1-开启',
  `think_head` varchar(50) DEFAULT NULL COMMENT '联想开始符',
  `think_tail` varchar(50) DEFAULT NULL COMMENT '联想结束符',
  `text_check_flag` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否进行文本检测',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='问答模型表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `chat_doc`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chat_doc` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `model_id` bigint NOT NULL COMMENT '模型主键',
  `chat_id` bigint DEFAULT NULL COMMENT '问答记录主键',
  `chat_no` varchar(100) NOT NULL COMMENT '流水号',
  `title` varchar(100) NOT NULL COMMENT '标题',
  `summary` varchar(500) NOT NULL COMMENT '摘要',
  `outline` text COMMENT '大纲',
  `content` longtext COMMENT '内容',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `chat_doc_chat_no_IDX` (`chat_no`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=134 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='问答文档';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `chat_faq`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chat_faq` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `model_id` bigint NOT NULL COMMENT '模型主键',
  `domain_dic` varchar(100) DEFAULT NULL COMMENT '二级领域字典值',
  `faq` text NOT NULL COMMENT '常见问题',
  `libraries` varchar(200) DEFAULT NULL COMMENT '知识库',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=904 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='模型场景问题表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `chat_library`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chat_library` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `model_id` bigint NOT NULL COMMENT '模型主键',
  `data_from` varchar(100) NOT NULL COMMENT '数据来源',
  `data_category` varchar(100) NOT NULL COMMENT '数据类别',
  `file_name` varchar(100) NOT NULL COMMENT '文件名称',
  `file_url` text NOT NULL COMMENT '文件地址',
  `publish_org` varchar(200) DEFAULT NULL COMMENT '发布单位',
  `publish_date` datetime NOT NULL COMMENT '发布日期',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8337 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='问答知识库';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `chat_model`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chat_model` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `model_type` smallint NOT NULL COMMENT '模型类型 1-AI助手 2-通用大模型 3-银行智能客服 4-国资AI助手',
  `assistant_type` smallint DEFAULT '1' COMMENT '助手类型【1-独立应用 2-合集 3-子集】',
  `parent_id` bigint DEFAULT NULL COMMENT '父集合主键ID',
  `model_name` varchar(100) NOT NULL COMMENT '模型名称',
  `model_code` varchar(100) DEFAULT NULL COMMENT '模型编码',
  `model_desc` text COMMENT '模型描述',
  `welcome` varchar(200) DEFAULT NULL COMMENT '欢迎语',
  `default_key` tinyint NOT NULL DEFAULT '0' COMMENT '是否默认模型',
  `show_key` tinyint NOT NULL DEFAULT '1' COMMENT '是否展示 0否 1是',
  `show_wechat` tinyint NOT NULL DEFAULT '1' COMMENT '微信端是否展示 0-否 1-是',
  `order_num` smallint NOT NULL DEFAULT '1' COMMENT '排序号',
  `use_type` smallint NOT NULL DEFAULT '1' COMMENT '使用方式 1-提问 2-跳转',
  `model_url` varchar(100) DEFAULT NULL COMMENT '模型跳转地址',
  `normal_model_url` varchar(100) DEFAULT NULL COMMENT '通用模型地址',
  `question_url` varchar(100) DEFAULT NULL COMMENT '问题请求地址',
  `question_data_url` varchar(100) DEFAULT NULL COMMENT 'gi数据url',
  `keyword_url` varchar(100) DEFAULT NULL COMMENT '关键词请求地址 目前只有银行智能客服和国资AI助手可以使用',
  `keyword_domain` varchar(100) DEFAULT NULL COMMENT '关键词查找领域',
  `evaluate_type` tinyint NOT NULL DEFAULT '0' COMMENT '评价形式 0无评价,1点赞点踩评价,2星级评价',
  `model_pic` mediumblob COMMENT '图片',
  `pic_name` varchar(50) DEFAULT NULL COMMENT '图片名',
  `web_icon` varchar(100) DEFAULT NULL COMMENT '网页图标',
  `wechat_icon` varchar(100) DEFAULT NULL COMMENT '小程序图标',
  `stream_type` tinyint NOT NULL DEFAULT '0' COMMENT '推流方式 0-不推流，1-增量 2-全量',
  `default_library` varchar(255) DEFAULT NULL COMMENT '默认知识库',
  `think_flag` tinyint NOT NULL DEFAULT '0' COMMENT '联想标识 0-关闭 1-开启',
  `think_head` varchar(50) DEFAULT NULL COMMENT '联想开始符',
  `think_tail` varchar(50) DEFAULT NULL COMMENT '联想结束符',
  `start_button` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否开屏发送推荐按钮',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  `evaluate_items` varchar(300) DEFAULT NULL COMMENT '点踩的时候的差评理由，字符串存储逗号分隔。',
  `deep_think_flag` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否支持深度思考',
  `deep_think_url` varchar(100) DEFAULT NULL COMMENT '深度思考地址',
  `web_search_flag` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否支持联网搜索',
  `web_search_url` varchar(100) DEFAULT NULL COMMENT '联网搜索地址',
  `file_transfer_flag` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否支持文件解析',
  `file_transfer_url` varchar(100) DEFAULT NULL COMMENT '文件解析地址',
  `tokenize_check_flag` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否检查tokenize',
  `tokenize_check_url` varchar(100) DEFAULT NULL COMMENT 'tokenize检查地址',
  `tokenize_check_limit` int DEFAULT NULL COMMENT 'tokenize限制数量',
  `prompt_generate_flag` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否拼装prompt',
  `prompt_generate_url` varchar(100) DEFAULT NULL COMMENT 'prompt生成地址',
  `text_check_flag` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否进行文本检测',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=35 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='问答模型表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `chat_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chat_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `model_id` bigint NOT NULL COMMENT '模型主键',
  `type` smallint NOT NULL DEFAULT '0' COMMENT '类型 0-应用 1-模型',
  `user_id` bigint NOT NULL COMMENT '用户主键',
  `chat_no` varchar(100) NOT NULL COMMENT '问答流水号',
  `question` longtext NOT NULL COMMENT '问题',
  `answer` longtext COMMENT '回答',
  `first` tinyint NOT NULL DEFAULT '0' COMMENT '是否第一个问题，0否，1是',
  `show` tinyint NOT NULL DEFAULT '1' COMMENT '是否展示，1是，0否',
  `answer_count` tinyint NOT NULL DEFAULT '1' COMMENT '回答次数，默认1',
  `feedback_result` tinyint DEFAULT NULL COMMENT '反馈结果：1点赞，0点踩',
  `feedback_content` text COMMENT '反馈内容，点踩时使用',
  `feedback_source` tinyint(1) DEFAULT '1' COMMENT '评价来源：0PC端，1移动端',
  `shield` tinyint(1) DEFAULT '0' COMMENT '0:未屏蔽, 1:已屏蔽',
  `deal` tinyint(1) DEFAULT '0' COMMENT '0:未处理，1:已处理',
  `deep_search_flag` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否深度搜索',
  `web_search_flag` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否联网搜索',
  `web_content` longtext COMMENT '网页搜索内容',
  `file_upload_flag` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否上传文件',
  `file_content` longtext COMMENT '文件内容',
  `file_info` text COMMENT '文件信息',
  `prompt_content` longtext COMMENT 'prompt内容',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=23138 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='问答记录表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `chat_write`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chat_write` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `chat_no` varchar(100) NOT NULL COMMENT '流水号',
  `write_article` longtext COMMENT '写作内容',
  `write_text` text COMMENT '选定文本',
  `write_id` varchar(100) DEFAULT NULL COMMENT '章节ID',
  `write_type` varchar(100) NOT NULL COMMENT '写作类型',
  `write_extras` varchar(200) DEFAULT NULL COMMENT '附加信息',
  `write_response` longtext COMMENT '响应内容',
  `write_flag` tinyint NOT NULL DEFAULT '0' COMMENT '是否写入 0-否，1-是',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `chat_write_chat_no_IDX` (`chat_no`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=13506 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='问答写作表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `file_pdf_rel`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `file_pdf_rel` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `original_file_id` bigint DEFAULT NULL COMMENT '原始文件id',
  `pdf_file_id` bigint DEFAULT NULL COMMENT '转换后的pdf文件id',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_id` bigint DEFAULT NULL COMMENT '创建人主键',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新人主键',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_original_file_id` (`original_file_id`),
  KEY `idx_pdf_file_id` (`pdf_file_id`)
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='文件-pdf文件关系表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `kb_node`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `kb_node` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '节点主键',
  `parent_id` bigint NOT NULL DEFAULT '-1' COMMENT '上级id(-1为根目录)',
  `node_name` varchar(255) NOT NULL COMMENT '文件/文件夹名称',
  `node_type` tinyint NOT NULL COMMENT '节点类型（1:文件夹,2:文件）',
  `file_id` bigint DEFAULT NULL COMMENT '文件id（sys_file_info主键）',
  `node_size` bigint DEFAULT NULL COMMENT '文件大小（字节）',
  `path` varchar(1000) DEFAULT NULL COMMENT '全路径',
  `parent_folder_ids` varchar(1000) DEFAULT NULL COMMENT '各级父文件夹ID以及当前id（以逗号隔开）',
  `dataset_id` varchar(64) DEFAULT NULL COMMENT 'Dify知识库ID',
  `dify_doc_id` varchar(64) DEFAULT NULL COMMENT 'Dify文档ID',
  `dify_batch` varchar(64) DEFAULT NULL COMMENT 'Dify索引批次号',
  `index_status` tinyint NOT NULL DEFAULT '0' COMMENT '索引状态（0:排队中 1:解析中 2:已完成 3:失败）',
  `completed_segments` int NOT NULL DEFAULT '0' COMMENT '已索引分段数',
  `total_segments` int NOT NULL DEFAULT '0' COMMENT '分段总数',
  `error_msg` varchar(1000) DEFAULT NULL COMMENT '失败原因',
  `create_id` bigint DEFAULT NULL COMMENT '创建人主键',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新人主键',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_create_id` (`create_id`)
) ENGINE=InnoDB AUTO_INCREMENT=78 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='知识库目录节点表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `llm_model_config`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `llm_model_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(100) NOT NULL COMMENT '配置名称',
  `base_url` varchar(500) NOT NULL COMMENT 'OpenAI兼容接口地址',
  `api_key` varchar(1024) NOT NULL COMMENT 'API Key(AES加密)',
  `model` varchar(200) NOT NULL COMMENT '模型名',
  `temperature` decimal(3,2) DEFAULT NULL COMMENT '温度(0-2)',
  `max_tokens` int DEFAULT NULL COMMENT '最大生成token数',
  `extra` text COMMENT '其他透传参数(JSON)',
  `enabled` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否启用: 0否 1是',
  `enabled_guard` tinyint GENERATED ALWAYS AS (if((`enabled` = 1),1,NULL)) VIRTUAL COMMENT '启用唯一约束辅助列',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_llm_model_config_name` (`name`),
  UNIQUE KEY `uk_llm_model_config_enabled` (`enabled_guard`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='智能体大模型通道配置';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `sentence_classification_rel`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sentence_classification_rel` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `sub_classification_id` bigint NOT NULL COMMENT '二级分类id（对应write_classification表id）',
  `sentence_id` bigint NOT NULL COMMENT '金句id（对应write_sentence表id）',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_id` bigint DEFAULT NULL COMMENT '创建人主键',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新人主键',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_sentence_id` (`sentence_id`),
  KEY `idx_sub_classification_id` (`sub_classification_id`)
) ENGINE=InnoDB AUTO_INCREMENT=48744 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='金句-分类关联表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `sys_config`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `param_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '参数编码',
  `param_value` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '参数值',
  `param_type` tinyint unsigned DEFAULT '1' COMMENT '类型   0：系统参数   1：非系统参数',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态  0：正常   1：停用',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `version` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '版本',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_param_code` (`param_code`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=39 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='参数管理';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `sys_dict`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_dict` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `dict_code` varchar(255) NOT NULL,
  `dict_name` varchar(255) NOT NULL,
  `item_name` varchar(255) NOT NULL,
  `item_value` varchar(500) NOT NULL,
  `order_num` int DEFAULT NULL,
  `remark` varchar(255) DEFAULT NULL,
  `create_id` bigint NOT NULL,
  `create_time` datetime NOT NULL,
  `update_id` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `tenant_id` bigint NOT NULL DEFAULT '0' COMMENT '租户id',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=110 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `sys_file_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_file_info` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '文件主键',
  `oss_type` varchar(20) NOT NULL COMMENT '对象存储类型',
  `original_name` varchar(255) DEFAULT NULL COMMENT '文件原始名称',
  `base_name` varchar(255) DEFAULT NULL COMMENT '文件名称（去除分隔符和扩展名）',
  `extension` varchar(20) DEFAULT NULL COMMENT '拓展名',
  `content_length` bigint DEFAULT NULL COMMENT '内容长度',
  `content_type` varchar(255) DEFAULT NULL COMMENT '内容类型',
  `s3_bucket_name` varchar(255) DEFAULT NULL COMMENT 'S3 桶名称',
  `s3_key` varchar(255) DEFAULT NULL COMMENT 'S3 文件 Key',
  `md5` varchar(32) DEFAULT NULL COMMENT '文件 MD5',
  `upload_id` varchar(100) DEFAULT NULL COMMENT '文件上传ID',
  `part_count` int DEFAULT NULL COMMENT '分片数量',
  `file_status` tinyint unsigned DEFAULT NULL COMMENT '文件状态',
  `create_id` bigint unsigned NOT NULL COMMENT '创建人主键',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `update_id` bigint unsigned DEFAULT NULL COMMENT '更新人主键',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `md5` (`md5`),
  KEY `name_md5` (`original_name`,`md5`)
) ENGINE=InnoDB AUTO_INCREMENT=6747 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `sys_file_parser`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_file_parser` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `file_id` bigint NOT NULL COMMENT '文件ID',
  `file_name` varchar(255) DEFAULT NULL COMMENT '文件名称',
  `task_id` varchar(100) NOT NULL COMMENT '解析任务ID',
  `task_type` smallint NOT NULL DEFAULT '0' COMMENT '任务类型 0-通用 1-素材',
  `parser_status` smallint NOT NULL DEFAULT '0' COMMENT '解析状态 0-进行中 1-成功 2-失败',
  `parser_code` smallint DEFAULT NULL COMMENT '解析响应码',
  `parser_msg` text COMMENT '解析消息',
  `parser_progress` double NOT NULL DEFAULT '0' COMMENT '解析进度',
  `md_content` longtext COMMENT 'markdown内容',
  `html_content` longtext COMMENT 'html内容',
  `detail_info` longtext COMMENT '内容详情',
  `total_page` int NOT NULL DEFAULT '0' COMMENT '总页数',
  `resp_status` smallint DEFAULT NULL COMMENT '请求响应码',
  `resp_msg` varchar(512) DEFAULT NULL COMMENT '请求响应消息',
  `callback_code` smallint DEFAULT NULL COMMENT '回调状态',
  `callback_msg` varchar(512) DEFAULT NULL COMMENT '回调消息',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `sys_file_parser_file_id_uindex` (`file_id`) COMMENT '文件唯一',
  UNIQUE KEY `sys_file_parser_task_uindex` (`task_id`,`task_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='文件解析表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `sys_login_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_login_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `status` tinyint unsigned NOT NULL COMMENT '状态  0：成功    1：失败',
  `ip` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '操作IP',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '用户名',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `login_time` datetime DEFAULT NULL COMMENT '创建时间',
  `way` tinyint NOT NULL DEFAULT '1' COMMENT '登录方式 1-电脑 2-微信',
  `remark` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_status` (`status`) USING BTREE,
  KEY `idx_create_date` (`login_time`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=53788 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='登录日志';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `sys_menu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_menu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `parent_id` bigint DEFAULT NULL COMMENT '上级ID，一级菜单为0',
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '名称',
  `url` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '菜单URL',
  `permissions` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '授权(多个用逗号分隔，如：sys:user:list,sys:user:save)',
  `type` tinyint unsigned DEFAULT NULL COMMENT '类型   1：目录  2：菜单   3：按钮',
  `icon` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '菜单图标',
  `sort` int DEFAULT NULL COMMENT '排序',
  `status` tinyint DEFAULT NULL COMMENT '状态  0：正常   1：停用',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `version` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '版本',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  `visible` tinyint unsigned DEFAULT NULL COMMENT '1可见 0不可见',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_pid` (`parent_id`) USING BTREE,
  KEY `idx_sort` (`sort`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=58 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='菜单管理';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `sys_operation_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_operation_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `operation` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '操作描述',
  `request_uri` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '请求URI',
  `request_method` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '请求方式',
  `request_params` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin COMMENT '请求参数',
  `request_time` int unsigned NOT NULL COMMENT '请求时长(毫秒)',
  `ip` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '操作IP',
  `username` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '操作者名称',
  `status` tinyint unsigned NOT NULL COMMENT '状态  0：成功   1：失败',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `version` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '版本',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_create_date` (`create_time`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=20290 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='操作日志';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `sys_role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '角色名称',
  `code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '角色编码',
  `status` tinyint DEFAULT '0' COMMENT '状态  0：正常   1：停用',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `version` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '版本',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  `role_type` tinyint NOT NULL DEFAULT '1' COMMENT '角色类型(0-内置 1-自定义) ',
  `role_order` tinyint DEFAULT '0' COMMENT '显示顺序 数字低的优先显示(显示在前)',
  `default_flag` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否默认角色',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=28 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='角色管理';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `sys_role_app`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_role_app` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `app_id` bigint NOT NULL COMMENT '应用主键',
  `role_id` bigint DEFAULT NULL COMMENT '角色主键',
  `app_type` tinyint NOT NULL DEFAULT '1' COMMENT '应用类型 1-悟道 2-助手 3-模型',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=122 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色应用关系';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `sys_role_bot`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_role_bot` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `bot_id` bigint NOT NULL COMMENT '模型主键',
  `role_id` bigint DEFAULT NULL COMMENT '角色主键',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=46 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色模型关系';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `sys_role_menu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_role_menu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `role_id` bigint DEFAULT NULL COMMENT '角色ID',
  `menu_id` bigint DEFAULT NULL COMMENT '菜单ID',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_role_id` (`role_id`) USING BTREE,
  KEY `idx_menu_id` (`menu_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=135 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='角色菜单关系';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `sys_role_model`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_role_model` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `model_id` bigint NOT NULL COMMENT '助手主键',
  `role_id` bigint DEFAULT NULL COMMENT '角色主键',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=206 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色助手关系';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `sys_role_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_role_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `role_id` bigint DEFAULT NULL COMMENT '角色ID',
  `user_id` bigint DEFAULT NULL COMMENT '用户ID',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_role_id` (`role_id`) USING BTREE,
  KEY `idx_user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1169 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='角色用户关系';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `sys_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '用户名',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '密码',
  `passwd_plaintext` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '密码明文',
  `nick_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '姓名',
  `avatar` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '头像',
  `work_num` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '工号',
  `dept` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '所属部门',
  `job` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '职位',
  `office_place` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '办公地点',
  `sex` tinyint unsigned DEFAULT NULL COMMENT '性别   0：女   1：男    2：保密',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '手机号',
  `hierarchy` tinyint unsigned DEFAULT NULL COMMENT '超级管理员   100：超级管理员   1普通用户',
  `status` tinyint DEFAULT NULL COMMENT '状态  0：正常   1：停用',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `version` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '版本',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  `data_source` tinyint NOT NULL DEFAULT '1' COMMENT '数据来源 1-电脑 2-微信 3-COP 4-OA 5-中台',
  `data_identify` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '数据标识 微信id或门户标识',
  `tenant_id` bigint NOT NULL DEFAULT '0' COMMENT '租户ID',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_username` (`username`) USING BTREE,
  KEY `idx_create_time` (`create_time`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=277 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='系统用户';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_generator_config`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_generator_config` (
  `id` int NOT NULL COMMENT '主键',
  `author` varchar(20) NOT NULL COMMENT '作者',
  `base_package` varchar(50) NOT NULL COMMENT '基础包名',
  `entity_package` varchar(20) NOT NULL COMMENT 'entity文件存放路径',
  `mapper_package` varchar(20) NOT NULL COMMENT 'mapper文件存放路径',
  `mapper_xml_package` varchar(20) NOT NULL COMMENT 'mapper xml文件存放路径',
  `service_package` varchar(20) NOT NULL COMMENT 'servcie文件存放路径',
  `service_impl_package` varchar(20) NOT NULL COMMENT 'serviceImpl文件存放路径',
  `controller_package` varchar(20) NOT NULL COMMENT 'controller文件存放路径',
  `is_trim` char(1) NOT NULL COMMENT '是否去除前缀 1是 0否',
  `trim_value` varchar(10) DEFAULT NULL COMMENT '前缀内容',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COMMENT='代码生成配置表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `template_classification_rel`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `template_classification_rel` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `sub_classification_id` bigint NOT NULL COMMENT '二级分类id（对应write_classification表id）',
  `template_id` bigint NOT NULL COMMENT '模板id（对应write_template表id）',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_id` bigint DEFAULT NULL COMMENT '创建人主键',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新人主键',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_template_id` (`template_id`),
  KEY `idx_sub_classification_id` (`sub_classification_id`)
) ENGINE=InnoDB AUTO_INCREMENT=48982 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='模板-分类关联表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `usage_feedback`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usage_feedback` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `data_type` tinyint NOT NULL DEFAULT '0' COMMENT '反馈类型 1-故障 2-建议 3-投诉',
  `data_content` text NOT NULL COMMENT '反馈内容',
  `data_source` tinyint NOT NULL COMMENT '反馈来源 1-pc 2-微信',
  `contact_way` varchar(100) DEFAULT NULL COMMENT '联系方式',
  `handle_result` tinyint NOT NULL DEFAULT '0' COMMENT '处理结果 0-未处理 1-已处理',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_create_time` (`create_time`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=69 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='使用反馈表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `user_favor_rel`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_favor_rel` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `user_id` bigint NOT NULL COMMENT '用户id',
  `biz_id` bigint NOT NULL COMMENT '业务id（收藏的金句或范文id）',
  `classification_type` tinyint NOT NULL COMMENT '分类类型（1-金句 2-范文）',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_id` bigint DEFAULT NULL COMMENT '创建人主键',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新人主键',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_biz_type` (`user_id`,`biz_id`,`classification_type`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_biz_id_type` (`biz_id`,`classification_type`)
) ENGINE=InnoDB AUTO_INCREMENT=68 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户收藏关联表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `wd_article_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wd_article_info` (
  `id` bigint NOT NULL COMMENT 'id',
  `conversation_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '会话id',
  `user_id` varchar(644) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户id',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '会话标题',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `dataset_id` int DEFAULT NULL COMMENT '数据集id',
  `dataset_name` varchar(644) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '数据集名称',
  `document_id` int DEFAULT NULL COMMENT '文档id',
  `document_name` varchar(644) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '文档名称',
  `document_url` varchar(644) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '文档链接',
  `duplicate_spans` varchar(644) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '高亮下标',
  `score` float DEFAULT NULL COMMENT '分数',
  `segment_id` varchar(644) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '分段id',
  `created_by` varchar(644) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '创建人',
  `updated_by` varchar(644) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '更新人',
  `message_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '消息id',
  `document_location` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '全文高亮起止坐标',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章信息';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `wd_chat_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wd_chat_info` (
  `id` bigint NOT NULL COMMENT 'id',
  `user_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户id',
  `conversation_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '会话id',
  `answer` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '回答',
  `question` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '问题',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `message_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '消息id',
  `comment_type` int DEFAULT NULL COMMENT '1-点赞 2-点踩',
  `reasoning_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '深度思考内容',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='悟道会话详情信息';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `wd_comment_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wd_comment_info` (
  `id` bigint NOT NULL COMMENT 'id',
  `score` int DEFAULT NULL COMMENT '评分（0-5）',
  `label` int DEFAULT NULL COMMENT '标签（1-答非所问， 2没有帮助 3-不够全面 4-逻辑问题）',
  `feedback` text COMMENT '反馈',
  `message_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '消息id',
  `user_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户id',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='悟道问答评论信息';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `wd_config_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wd_config_info` (
  `id` bigint NOT NULL,
  `name` varchar(255) NOT NULL COMMENT '应用名称',
  `access_key` varchar(128) NOT NULL COMMENT '访问密钥',
  `secret_key` varchar(128) NOT NULL COMMENT '私密密钥',
  `appid` varchar(128) NOT NULL COMMENT 'APPID',
  `url` varchar(255) NOT NULL COMMENT '请求地址',
  `is_default` tinyint NOT NULL DEFAULT '1' COMMENT '是否默认（0-否， 1-是）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `icon_url` varchar(128) DEFAULT NULL COMMENT '图标地址',
  `app_desc` text COMMENT '应用描述',
  `welcome_msg` text COMMENT '欢迎语',
  `is_deepthink` tinyint DEFAULT '0' COMMENT '是否启用深度思考（0-否 1-是）',
  `is_online_search` tinyint DEFAULT '0' COMMENT '是否启用联网搜索（0-否 1-是）',
  `is_upload_file` tinyint DEFAULT '0' COMMENT '是否启用文件上传（0-否 1-是）',
  `is_associate_search` tinyint DEFAULT '0' COMMENT '是否启用联想搜索（0-否 1-是）',
  `recommend_question_type` tinyint DEFAULT '0' COMMENT '推荐问配置方式（0-无配置 1-调用悟道 2-本地配置 3-调用服务）',
  `service_url` varchar(128) DEFAULT NULL COMMENT '调用服务地址（推荐问配置为调用服务是有）',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='悟道配置信息';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `wd_conversation_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wd_conversation_info` (
  `id` bigint NOT NULL COMMENT 'id',
  `conversation_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '会话id',
  `user_id` varchar(644) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户id',
  `name` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '会话标题',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否删除（0-否 1-是）',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='悟道会话信息';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `wd_local_question_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wd_local_question_info` (
  `id` bigint NOT NULL,
  `appid` varchar(128) NOT NULL COMMENT 'APPID',
  `question` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '问题',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='悟道本地配置推荐问信息表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `write_article`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `write_article` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `sub_classification_id` bigint DEFAULT NULL COMMENT '二级分类id（对应write_classification表id）',
  `article_title` varchar(300) NOT NULL COMMENT '范文标题',
  `article_content` longtext NOT NULL COMMENT '范文内容',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_id` bigint DEFAULT NULL COMMENT '创建人主键',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新人主键',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_sub_classification_id` (`sub_classification_id`)
) ENGINE=InnoDB AUTO_INCREMENT=57876 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='写作范文表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `write_chat`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `write_chat` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `doc_id` bigint NOT NULL COMMENT '文档ID',
  `chat_no` varchar(50) NOT NULL COMMENT '流水号',
  `type` smallint NOT NULL DEFAULT '1' COMMENT '聊天类型 1-写作AI助手',
  `question` text NOT NULL COMMENT '用户提问内容',
  `answer` longtext COMMENT 'AI回答内容',
  `file_id` varchar(1000) DEFAULT NULL COMMENT '文件id，用逗号分割',
  `reference` longtext COMMENT '文件内容',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=156 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='写作聊天记录';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `write_classification`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `write_classification` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `parent_id` bigint DEFAULT '-1' COMMENT '父分类id，-1表示一级分类',
  `classification_name` varchar(50) DEFAULT NULL COMMENT '分类名称',
  `classification_type` tinyint DEFAULT NULL COMMENT '分类类型（1-金句 2-范文 3-模板）',
  `level` tinyint DEFAULT '1' COMMENT '层级',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_id` bigint DEFAULT NULL COMMENT '创建人主键',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新人主键',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_classification_type` (`classification_type`),
  KEY `idx_level` (`level`)
) ENGINE=InnoDB AUTO_INCREMENT=1955 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='写作分类表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `write_doc`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `write_doc` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `title` varchar(100) NOT NULL COMMENT '标题',
  `content` longtext COMMENT '内容',
  `summary` text COMMENT '摘要',
  `outline` text COMMENT '大纲',
  `scene` varchar(100) DEFAULT NULL COMMENT '场景',
  `keywords` varchar(100) DEFAULT NULL COMMENT '关键词',
  `words` int NOT NULL DEFAULT '0' COMMENT '字数',
  `status` smallint NOT NULL DEFAULT '0' COMMENT '文档状态 0-未就绪 10-格式未转换 100-可使用',
  `source` smallint NOT NULL DEFAULT '1' COMMENT '来源 1-生成,2-上传',
  `reason` text COMMENT '发文背景',
  `matter` text COMMENT '发文事项',
  `template_id` bigint DEFAULT NULL COMMENT '选择模板',
  `reference` text COMMENT '参考文档',
  `bid_content` longtext COMMENT '招标文件文本内容',
  `bid_template_id` bigint DEFAULT NULL COMMENT '投标文件模板文件id(MinIO)',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  `content_bak` longblob COMMENT '内容字段',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=836 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='写作文档';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `write_doc_compare`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `write_doc_compare` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `title` varchar(500) NOT NULL COMMENT '标题',
  `source_id` bigint DEFAULT NULL COMMENT '源文档id',
  `source_type` smallint NOT NULL DEFAULT '0' COMMENT '文档分类 1-我的文档 2-素材库 3-范文库 4-本地上传',
  `target_id` bigint DEFAULT NULL COMMENT '目标文档id',
  `target_type` smallint NOT NULL DEFAULT '0' COMMENT '文档分类 1-我的文档 2-素材库 3-范文库 4-本地上传',
  `algo_result` json DEFAULT NULL COMMENT '算法结果',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=135 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='文档对比';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `write_image`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `write_image` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `library_id` bigint NOT NULL COMMENT '所属图库id',
  `image_name` varchar(200) DEFAULT NULL COMMENT '图片名称',
  `file_id` bigint DEFAULT NULL COMMENT '文件id',
  `url` varchar(1024) DEFAULT NULL COMMENT '图片url',
  `image_size` bigint DEFAULT NULL COMMENT '图片大小(字节)',
  `create_id` bigint NOT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_library_id` (`library_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1732 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='图片表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `write_image_library`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `write_image_library` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `library_name` varchar(100) NOT NULL COMMENT '图库名称',
  `library_desc` varchar(500) DEFAULT NULL COMMENT '图库描述',
  `create_id` bigint NOT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_create_id` (`create_id`)
) ENGINE=InnoDB AUTO_INCREMENT=28 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='图片库表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `write_material`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `write_material` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `parent_id` bigint NOT NULL COMMENT '上级id(-1为根目录)',
  `material_type` tinyint DEFAULT '1' COMMENT '素材类型（1:文件夹,2:文件）',
  `material_status` tinyint DEFAULT NULL COMMENT '状态(1:解析中、2:失败 3:已完成)',
  `file_name` varchar(200) DEFAULT NULL COMMENT '文件名称',
  `file_id` bigint DEFAULT NULL COMMENT '文件id',
  `path` varchar(1200) DEFAULT NULL COMMENT '路径',
  `parent_folder_ids` varchar(2000) DEFAULT NULL COMMENT '各级父文件夹ID以及当前文件夹id（以逗号隔开）',
  `url` varchar(1024) DEFAULT NULL COMMENT '文件url',
  `material_size` bigint DEFAULT NULL COMMENT '文件大小',
  `material_content` longtext COMMENT '文件内容',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_id` bigint NOT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `label_name` varchar(2000) DEFAULT NULL COMMENT '标签',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6195 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='素材库表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `write_proofread`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `write_proofread` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `name` varchar(50) NOT NULL COMMENT '分类名称',
  `type` tinyint NOT NULL DEFAULT '1' COMMENT '分类类型（0-普通 1-敏感）',
  `keywords` text COMMENT '关键词，多个用,分割',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_id` bigint DEFAULT NULL COMMENT '创建人主键',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新人主键',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='写作校对配置表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `write_scene`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `write_scene` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `category` varchar(100) NOT NULL COMMENT '分类',
  `types` varchar(500) NOT NULL COMMENT '类型',
  `create_id` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='写作场景';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `write_sentence`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `write_sentence` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `sentence_content` varchar(1000) NOT NULL COMMENT '金句内容',
  `sentence_scene` varchar(255) DEFAULT NULL COMMENT '金句场景',
  `leader_name` varchar(50) DEFAULT NULL COMMENT '领导人姓名',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_id` bigint DEFAULT NULL COMMENT '创建人主键',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新人主键',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=48712 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='写作金句表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `write_template`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `write_template` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `file_id` bigint DEFAULT NULL COMMENT '文件id',
  `template_name` varchar(100) DEFAULT NULL COMMENT '模板名称',
  `template_content` longtext COMMENT '解析内容',
  `template_parse_content` longtext COMMENT '素材解析内容',
  `preview_pic_url` varchar(500) DEFAULT NULL COMMENT '预览图片url',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_id` bigint DEFAULT NULL COMMENT '创建人主键',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_id` bigint DEFAULT NULL COMMENT '更新人主键',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_file_id` (`file_id`)
) ENGINE=InnoDB AUTO_INCREMENT=255 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='写作模板表';
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

