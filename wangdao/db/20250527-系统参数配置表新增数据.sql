update sys_config set status = 0 where status is null;

alter table sys_config
    modify status tinyint default 0 not null comment '状态  0：正常   1：停用';

INSERT INTO aimodel_doc.sys_config (param_code, param_value, param_type, status, create_id, create_time, update_id, update_time, version, remark) VALUES ('ai_write_file_upload_url', 'http://10.62.32.26:8797/PDF-Parser', 0, 0, 1, '2025-05-27 10:08:33', 1, '2025-05-27 10:08:33', null, '公文写作-文档解析请求');
INSERT INTO aimodel_doc.sys_config (param_code, param_value, param_type, status, create_id, create_time, update_id, update_time, version, remark) VALUES ('ai_write_file_callback_url', 'http://10.62.25.2:30102/api/parser/callback', 0, 0, 1, '2025-05-27 10:12:10', 1, '2025-05-27 10:12:10', null, '公文写作-文档解析回调');
