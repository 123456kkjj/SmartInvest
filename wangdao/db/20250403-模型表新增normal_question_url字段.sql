alter table chat_model
    add normal_model_url varchar(100) null comment '问题请求地址' after question_url;
alter table chat_faq
    add domain_id bigint null comment '二级领域' after model_id;
alter table chat_faq
    change domain_id domain_dic varchar(100) null comment '二级领域字典值';
