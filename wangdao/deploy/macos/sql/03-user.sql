SET NAMES utf8mb4;
INSERT INTO `sys_user`
(`id`,`username`,`password`,`passwd_plaintext`,`nick_name`,`status`,`hierarchy`,`create_id`,`create_time`,`update_id`,`update_time`,`version`,`data_source`,`data_identify`,`tenant_id`)
VALUES
(1,'admin','$2a$10$1gD1qm2Hx4r1vKhWBQoqUeUlKc6e8XZ/nCnFPnWEwfHjG220hqQ72',NULL,'管理员',0,100,1,NOW(),1,NOW(),NULL,1,'admin',0);
