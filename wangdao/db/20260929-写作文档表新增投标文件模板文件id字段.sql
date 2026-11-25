alter table write_doc
    add bid_template_id bigint null comment '投标文件模板文件id(MinIO)' after bid_content;
