alter table write_doc
    add status smallint default 0 not null comment '文档状态 0-未就绪 10-格式未转换 100-可使用' after words;

update write_doc set status = 100 where content is not null;