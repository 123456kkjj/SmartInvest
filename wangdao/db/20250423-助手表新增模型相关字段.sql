alter table chat_model
add deep_think_flag      bit      default b'0'            not null comment '是否支持深度思考',
add deep_think_url       varchar(100)                     null comment '深度思考地址',
add web_search_flag      bit      default b'0'            not null comment '是否支持联网搜索',
add web_search_url       varchar(100)                     null comment '联网搜索地址',
add file_transfer_flag   bit      default b'0'            not null comment '是否支持文件解析',
add file_transfer_url    varchar(100)                     null comment '文件解析地址',
add tokenize_check_flag  bit      default b'0'            not null comment '是否检查tokenize',
add tokenize_check_url   varchar(100)                     null comment 'tokenize检查地址',
add tokenize_check_limit int                              null comment 'tokenize限制数量',
add prompt_generate_flag bit      default b'0'            not null comment '是否拼装prompt',
add prompt_generate_url  varchar(100)                     null comment 'prompt生成地址',
add text_check_flag      bit      default b'0'            not null comment '是否进行文本检测';