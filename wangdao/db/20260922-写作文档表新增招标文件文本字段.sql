alter table write_doc
    add bid_content longtext null comment '招标文件文本内容' after reference;
