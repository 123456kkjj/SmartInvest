# 望道大模型
## 项目文档

### 简介
后端采用SpringBoot、SpringSecurity、Redis&Jwt
数据层采用Mybatis-Plus和Mybatis，接口文档使用Swagger3
这是一个简单的框架脚手架，已经有了全局异常捕获

内置功能
1.系统用户：完成系统用户的增删改查

2.登录日志：用户登录日志记录

3.操作日志：采用AOP，可以进行查询查看

4.系统接口：根据业务代码生成相关的api接口文档

5.连接池监视：采用阿里的druid

技术选型
1.系统环境：

jdk1.8
servlet3.0
Apache Maven 3.6
2.主框架

SpringBoot 2.7.2
SpringFramework 5.3.2
SpringSecurity 5.7.2
3.持久层

MybatisPlus 3.5.2
Alibaba druid 1.2.11
hibernate - validator 6.3.2

### 接口文档
http://localhost/api/doc.html
http://localhost/api/swagger-ui/index.html

### druid监控
http://127.0.0.1/api/druid
<br/>账号: ${spring.datasource.druid.statViewServlet.login-username}
<br/>密码: ${spring.datasource.druid.statViewServlet.login-password}