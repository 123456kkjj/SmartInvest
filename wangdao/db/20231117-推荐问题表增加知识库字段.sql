ALTER TABLE aimodel.chat_faq ADD libraries varchar(200) NULL COMMENT '知识库';
ALTER TABLE aimodel.chat_faq CHANGE libraries libraries varchar(200) NULL COMMENT '知识库' AFTER faq;
