# 个人版后台管理接口检查清单

> 适用：`app.mode=personal`（个人版）时，后端通过 `PersonalModeGuardInterceptor` 拦截后台管理接口。
> 代码位置：`wangdao/src/main/java/com/grgbanking/wangdao/base/config/PersonalModeGuardInterceptor.java`

## 一、新增接口时怎么判断

1. **它是不是"后台管理"功能？**
   - 管理类：用户 / 角色 / 菜单 / 字典管理、系统参数、操作日志、登录日志、水印设置、申请审批、文件管理列表。
   - 业务类：模板库、金句库、范文库、知识库、文件上传/下载、文档解析、PDF 转换、MinerU、模型配置、当前用户、修改密码。
2. **管理接口**：把路径前缀加入 `BLOCK_PREFIXES`，或把精确路径加入 `isManagementBlocked` 的精确判断。
3. **业务接口但路径命中管理前缀**：在 `isBusinessAllowed` 中补充放行规则（例如 `/manage/sys/dict/{code}/items`、`/manage/sys/user/current`）。
4. **纯业务接口且不命中管理前缀**：无需改动，默认放行。

## 二、当前拦截清单（个人版返回 403）

| 前缀 / 路径 | 说明 |
| --- | --- |
| `/manage/sys/user`（除 `current` / `updatePassword` / `listAll`） | 用户管理：增删改、重置密码、查看密码、分页、导入导出、角色/模型授权 |
| `/manage/sys/role` | 角色管理 |
| `/system/menu` | 菜单管理 |
| `/manage/sys/dict`（除 `*/items`） | 字典管理 |
| `/manage/sys/config` | 系统参数配置 |
| `/manage/sys/operationLog` | 操作日志 |
| `/manage/sys/loginLog` | 登录日志 |
| `/manage/sys/watermark`（除 `getSetting`） | 水印设置 |
| `/manage/sys/apply` | 申请管理 |
| `/manage/sys/files/pageQuery`、`/manage/sys/files/getByIdList` | 文件管理列表 |

## 三、当前放行清单（个人版业务依赖）

- `/manage/sys/user/current`、`/manage/sys/user/updatePassword`、`/manage/sys/user/listAll`
- `/manage/sys/dict/{code}/items`（字典项读取）
- `/manage/sys/watermark/getSetting`（水印配置读取）
- `/manage/sys/files`（上传、`/{id}` 详情、`/{id}/stream`、`/{id}/bytes` 下载、删除）
- `/manage/sys/template/**`、`/manage/sys/sentence/**`、`/manage/sys/article/**`
- `/manage/sys/file-parser/**`、`/manage/sys/mineru/**`、`/manage/sys/pdf/**`
- `/knowledge/**`、`/agent/model-config/**`、`/auth/**`

## 四、验证方法

个人版（`APP_MODE=personal`）带登录 token：

```bash
# 预期 403
curl -X POST -H "Authorization: <token>" -H "Content-Type: application/json" \
  http://127.0.0.1:8082/api/manage/sys/user/pageQuery -d '{}'

# 预期 200
curl -H "Authorization: <token>" http://127.0.0.1:8082/api/manage/sys/user/current
```

企业版（`APP_MODE=enterprise`）上述请求应全部为 200。

## 五、注意事项

- `BLOCK_PREFIXES` 是黑名单：新增管理接口**不会自动拦截**，务必按本清单检查。
- 若管理接口继续增多，建议将管理端点统一收敛到 `/admin/**` 前缀后整体拦截。
- 前端入口隐藏与后端拦截要成对：新管理页在个人版应通过 `isPersonalMode` 隐藏入口、并由路由守卫拦截。
