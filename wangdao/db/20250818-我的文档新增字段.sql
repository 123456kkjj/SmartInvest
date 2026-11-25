alter table write_doc
    add reason text null comment '发文背景' after source;

alter table write_doc
    add matter text null comment '发文事项' after reason;

alter table write_doc
    add template_id bigint null comment '选择模板' after matter;

alter table write_doc
    add reference text null comment '参考文档' after template_id;

