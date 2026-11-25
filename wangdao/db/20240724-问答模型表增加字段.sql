ALTER TABLE aimodel.`chat_model`
ADD COLUMN `question_data_url` varchar(100) NULL COMMENT 'gi数据url' AFTER `question_url`;
