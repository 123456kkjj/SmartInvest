# 项目改动记忆（滚动更新）

> 用途：记录每次改动的时间、内容、涉及文件与回滚方式，便于后续继续开发或回滚。
> 约定：每次改动后在本文件顶部按日期追加一条；只记录结论与关键位置，不记录密码等敏感信息。

## 环境速查（本地开发）

| 服务 | 地址/端口 | 启动方式 |
| --- | --- | --- |
| 前端（个人版） | http://127.0.0.1:8010 | `$env:VUE_APP_MODE='personal'; npx vue-cli-service serve --port 8010`（目录 `zhitouAssistant`） |
| 前端（企业版） | http://127.0.0.1:8010 | 去掉 `VUE_APP_MODE` 后 `npm run serve` |
| 后端 | http://127.0.0.1:8082/api | `MYSQL_PASSWORD=<本地MySQL密码>; java -jar target\wangdao-0.1-SNAPSHOT.jar --spring.profiles.active=dev --app.mode=personal --server.port=8082`（目录 `wangdao`） |
| MySQL | 3306 | Windows 服务 `MySQL80`；root 密码由环境变量 `MYSQL_PASSWORD` 注入，不写入代码 |
| Redis | 6379 | 本地服务 |
| Docker Desktop | - | `D:\DevRoot\Tools\docker\app\Docker Desktop.exe`（WSL 发行版 `docker-desktop`，默认停止） |
| MinerU 云 API | https://mineru.net | 文档解析改为官方云 API，后端启动需注入 `MINERU_TOKEN`（不写代码/仓库）；本地不再需要 8000 端口容器 |
| Milvus / Gotenberg | 19530 / 13000 | `D:\DevRoot\Tools\ai-stack` 下 `docker compose up -d`（Gotenberg 仍用于 HTML/扫描件转 PDF） |

## 2026-11-27 P4 零配置单机安装包（内嵌 MySQL）+ 改名 SmartInvest

**产物**：`D:\DevRoot\DevProject\installer\output\SmartInvestSetup.exe`（389 MB）。

**内嵌组件（客户零配置）**：
- JRE（jlink 76MB）、后端 + 前端（`smartinvest.jar`）、MySQL 8.0.46、Redis、MinIO。
- 端口隔离：MySQL 3307、Redis 6380、MinIO 9100/9101、后端 8082，避免与本机已有服务冲突。
- 首次启动 `init-db.bat` 自动：`mysqld --initialize-insecure` → 建库 → 导入 `sql/00-init.sql`（建库）、`01-schema.sql`（54 张表结构）、`02-data.sql`（sys_* 基础数据 84KB）、`03-user.sql`（admin，无明文密码）→ 启动。
- 用户数据/授权/日志在 `%LOCALAPPDATA%\XingeSingle`（目录未改名，兼容已有测试数据）。
- 安装向导不再要求输入 MySQL 密码。

**基础数据来源**：从本机 `aimodel_doc` 用 mysqldump 导出；已剔除 `llm_model_config`（含 API Key）、`app_wd_config`（含外部密钥）、`chat_*`/`t_generator_config`，`sys_user.passwd_plaintext` 置 NULL。

**启动体验**：
- `launcher.ps1`（PowerShell WinForms）：双击桌面图标显示「正在启动，请稍候…」，隐藏命令行，就绪后自动用 Edge 独立窗口打开；超时弹友好提示。
- 桌面/开始菜单快捷方式指向 launcher（通过 powershell 隐藏窗口）。

**改名 SmartInvest**（用户选择：对外名称 + 模块/artifactId，Java 包名不变）：
- pom `<name>SmartInvest</name>`、`<artifactId>smartinvest</artifactId>`，jar 名 `smartinvest-0.1-SNAPSHOT.jar`。
- 前端 `package.json name=smartinvest`。
- 安装包 `SmartInvestSetup.exe`、安装目录 `{autopf}\SmartInvest`、应用名 SmartInvest。
- 启动器窗口标题 SmartInvest。
- 未改：Java 包名 `com.grgbanking.wangdao`、数据库名 `aimodel_doc`、MinIO bucket `wangdao-web`、前端中文品牌「信鸽标投」。

**验证**：本机用内嵌实例完整跑通——MySQL 3307 初始化成功（54 表、admin、41 菜单、98 字典）；Redis 6380、MinIO 9100、后端 8082；`/api/app/info`、`/api/app/license/status`(TRIAL)、`/api/app/auto-login`(返回 Authorization token) 全部 200。

**说明**：
- 安装包未签名，SmartScreen 可能提示未知发布者。
- 旧验证版 `XingeSingleSetup.exe` 仍保留在 output，可删除。

## 2026-11-27 P3 单机版验证安装包（Inno Setup）

**产物**：`D:\DevRoot\DevProject\installer\output\XingeSingleSetup.exe`（329 MB，未签名）。

**工具**：Inno Setup 7（`D:\Soft\InnoSetup\Inno Setup 7\ISCC.exe`；此前默认路径/PATH 未找到，属排查遗漏）。

**包内容**（`installer\pkg`）：
- `runtime/`：jlink 精简 JRE（76 MB）。
- `app/wangdao.jar`：后端 + 前端（后端托管，访问 `/api/`）。
- `redis/`、`minio/`：绿色版（**已排除 MinIO 的 data/data-v2 业务文件**）。
- `start.bat` / `stop.bat`：启动 Redis/MinIO/后端并用 Edge `--app` 打开。
- 安装向导输入本机 MySQL(3306) 密码，写入 `{app}\config\db.env`。

**当前限制（验证版）**：
- 复用本机 MySQL，未内嵌 MySQL 初始化；正式版需内嵌 MySQL（schema 合并 + 端口隔离 3307/6380/9100）。
- 未做代码签名，Windows SmartScreen 可能提示未知发布者。
- 运行时数据（授权/日志）在 `%LOCALAPPDATA%\XingeSingle`，卸载不删除。

**重新编译**：
```bat
"D:\Soft\InnoSetup\Inno Setup 7\ISCC.exe" "D:\DevRoot\DevProject\installer\installer.iss"
```

## 2026-11-27 P2 个人版后台自动登录（打开即用）

**目标**：个人版无需输入账号密码，启动后自动用内置账号登录，实现「打开即用」。

**后端**：
- `AppProperties` 新增 `personalUsername`（`app.personal-username`，默认 `admin`）。
- `ILoginService.personalAutoLogin` + `LoginServiceImpl` 实现：仅 `personal` 模式开放；授权为 `EXPIRED/INVALID` 时拒绝；按配置账号查出用户 → `new LoginUser(user)` → `tokenUtil.createToken`，并记录登录日志。
- `SysLoginController` 新增 `POST /app/auto-login`（免认证）。
- `SecurityConfig` 放行 `/app/auto-login`；`application.yml` 增加 `app.personal-username`。

**前端**：
- `router/guard.ts`：无 token 且为个人版时调用 `/app/auto-login`，成功 `setToken` 后重进路由；用 `autoLoginTried` 标记只尝试一次，避免失败死循环。

**验证**：`mvn -q -DskipTests compile` 通过；`npx vue-cli-service build --dest dist-verify` 通过（0 error，临时目录已删）。

**注意**：
- 默认账号 `admin`；因个人版服务端守卫已拦截 `/manage/sys/**`，自动登录为管理员账号也不会开放后台管理。
- 未激活时自动登录被后端拒绝，前端停留在激活页。
- 企业版（非 personal）不触发自动登录，仍走正常登录。

**回滚**：还原 `AppProperties`、`ILoginService`、`LoginServiceImpl`、`SysLoginController`、`SecurityConfig`、`application.yml`、`guard.ts` 对应改动。

## 2026-11-27 P1.7 厂商签发脚本（gen-keys / sign-license）

**新增**（`wangdao/tools/`，纯英文批处理，避免 cmd 按 ANSI 解析中文破坏语法）：
- `gen-keys.bat`：生成 RSA 密钥对，默认输出 `D:\DevRoot\DevProject\license-keys`（项目外，不入库），可传参覆盖。
- `sign-license.bat`：签发激活码；首次自动执行 `mvn dependency:copy-dependencies`；私钥默认 `..\..\license-keys\license-private.pem`，支持环境变量 `LICENSE_PRIVATE_KEY` 覆盖。

**用法**：
```bat
cd wangdao
tools\sign-license.bat <机器码> [客户名] [有效天数，0=永久] [授权编号]
```

**验证**：本机签发成功，输出激活码字符串（与内置公钥同一密钥对）。

**回滚**：删除 `wangdao/tools/` 两个 bat。

## 2026-11-27 P1.6 前端激活页 + 授权拦截

**新增**：
- `views/license/Activate.vue`：显示机器码（可复制）、授权状态/试用剩余、激活码输入框；激活成功提示并跳登录。
- `router/modules/whiteList.ts`：新增免登录路由 `/activate`。

**改动**：
- `utils/env.ts`：新增 `LicenseStatus` 类型、`getLicenseStatus`、`isLicenseBlocked`、`loadLicenseStatus`（幂等，`force` 用于激活后刷新）。
- `router/guard.ts`：路由切换时若状态为 `EXPIRED/INVALID` 且目标非 `/activate`，统一跳激活页。
- `utils/request.ts`：HTTP 403 + `code=4031` 时跳 `/activate`，不弹通用错误。
- `main.ts`：启动并行拉取 `/app/info` 与 `/app/license/status`。

**验证**：`npx vue-cli-service build --dest dist-verify` 通过（临时目录已删除）。`enabled=false` 时状态 `DISABLED`，不拦截。

**注意**：
- 激活成功后暂跳 `/login`，「打开即用/后台自动登录」留到 P2 实现。
- 前端失败不锁定系统：`/app/license/status` 拉取失败时不跳激活页，避免后端异常导致不可用。

**回滚**：删除 `views/license/Activate.vue`、白名单 `/activate` 路由；还原 `env.ts`（删除授权段）、`guard.ts` 的授权检查、`request.ts` 的 4031 分支、`main.ts` 的 `Promise.allSettled`。

## 2026-11-27 P1.5 未激活拦截器

**目标**：授权过期/无效时拦住业务接口，只放行激活、登录、机器码与静态资源，形成后端闭环。

**新增**：
- `base/license/LicenseGuardInterceptor`：仅 `app.license.enabled=true` 生效；`ACTIVATED/TRIAL/DISABLED` 放行，`EXPIRED/INVALID` 返回 HTTP 403 + `{"code":4031,"msg":"软件未激活或授权已过期，请先激活","state":"..."}`。
- `base/license/LicenseGuardConfig`：拦 `/**`，排除 `/app/**`、登录相关、`/v1/**`、长连接、静态资源、公开资源、swagger。

**测试**（`LicenseGuardInterceptorTest`）：未启用放行、已激活/试用放行、过期/无效 403（含 `code:4031`）、OPTIONS 放行，共 6 个用例通过。

**说明**：
- 与 `PersonalModeGuardInterceptor` 并存，各管各的前缀，互不影响。
- 未激活时用户仍可调用 `/app/license/*` 与 `/app/machine-code`，便于前端跳激活页。

**回滚**：删除两个类即可（无其他改动）。

## 2026-11-27 P1 后端离线授权模块（激活 / 验签 / 试用 / 容错）

**目标**：为单机版提供离线授权闭环：机器码 → 私钥签发激活码 → 客户端验签激活 → 状态查询。

**新增**（包 `com.grgbanking.wangdao.base.license`）：
- `LicensePayload`：授权载荷 `{v,id,cust,mc,cap,iat,exp}`，`exp=0` 永久。
- `LicenseCrypto`：RSA-2048 + `SHA256withRSA`，PEM 读写、密钥对生成。
- `LicenseCodec`：激活码 = `base64url(payloadJson) + "." + base64url(signature)`。
- `LicenseProperties`：`app.license.*`（`enabled` 默认 false、`public-key`、`data-dir`、`trial-days` 默认 7）。
- `LicenseStore`：本地 `license.json`（激活记录 + 因子指纹快照）与 `trial.json`（首次启动时间）。
- `LicenseService`：状态机 `DISABLED/TRIAL/ACTIVATED/EXPIRED/INVALID`；激活时**严格匹配机器码**，激活后按**因子指纹容错 ≥3**（少因子自动收敛）；公钥缓存。
- `LicenseController`：`GET /app/license/status`、`POST /app/license/activate`（登录前可访问）。
- `tool/LicenseKeyGenerator`：生成密钥对；`tool/LicenseGenerator`：用私钥签发激活码。

**配置/安全**：
- `application.yml` 新增 `app.license` 段（默认 `enabled=false`，企业版不受影响；单机版安装器设 `LICENSE_ENABLED=true`）。
- `SecurityConfig` 放行 `/app/license/**`。
- 内置公钥 `resources/license/license-public.pem`（对应私钥在 `D:\DevRoot\DevProject\license-keys\license-private.pem`，**项目外、严禁入库**）。
- `.gitignore` 增加 `license-private.pem` 兜底。

**测试（`LicenseServiceTest` + `MachineCodeServiceTest`）**：
- 试用 → 激活 → 已激活；错误机器码拒绝；篡改拒绝；到期拒绝；容错 5 中 3 通过 / 2 中 2 通过。
- `mvn -q "-Dtest=MachineCodeServiceTest,LicenseServiceTest" test` 通过；`mvn -q -DskipTests compile` 通过。

**注意**：
- 离线授权的通病：用户删本地 `trial.json`/`license.json` 可重置试用，后续可加多位置校验/服务端兜底。
- 激活码为字符串（RSA 签名较长，约 600 字符），复制粘贴使用。
- 待做：未激活拦截器、前端激活页、签发工具打包。

**回滚**：删除 `base/license` 包与 `resources/license/license-public.pem`；还原 `application.yml` 的 `app.license` 段、`SecurityConfig` 的 `/app/license/**`、`.gitignore` 的私钥规则。

## 2026-11-27 P0 机器码采集 POC 完成（feature/single-machine-license）

**目标**：验证 Windows 下能否稳定采集硬件指纹并生成机器码，为离线激活打地基。

**新增**（包 `com.grgbanking.wangdao.base.license`）：
- `MachineCodeService`：采集 5 个因子——`machineGuid`（注册表，最稳定）、`baseboard`、`cpu`、`disk`（系统盘 Index=0）、`mac`（Java 原生，过滤虚拟/回环/蓝牙网卡）；无效占位值（如 `To be filled by O.E.M.`）自动剔除。
- `MachineCodeInfo`：返回机器码 + 因子明细 + 因子指纹（POC 调试用）。
- `MachineCodeController`：`GET /app/machine-code`（登录前可访问）。
- `base/security/config/SecurityConfig.java`：`/app/machine-code` 加入 permitAll。

**算法**：
- 因子指纹 = SHA-256(值) 前 16 位 hex。
- 机器码 = 因子指纹排序拼接 → SHA-256 前 20 位 hex → 每 4 位分组（如 `DB73-DC2A-72E8-1EB6-A6C5`）。
- 容错：`matches(savedHashes, 3)`——5 因子命中 ≥3 即认作同一台，防换网卡/虚拟机误锁。

**验证**：
- `mvn -q -Dtest=MachineCodeServiceTest test` 通过。
- 本机（Windows 11）采集到 5 个因子，机器码 `DB73-DC2A-72E8-1EB6-A6C5`。
- `mvn -q -DskipTests compile` 通过。

**注意**：
- POC 接口 `factors` 返回原始硬件序列号，仅本地调试；正式版只下发 `machineCode`。
- 机器码与硬件相关，换机器会不同，需在目标机复测。

**回滚**：删除 `base/license` 包（含 `MachineCodeServiceTest`），`SecurityConfig` 的 `/app/machine-code` 还原为仅 `/app/info`。

## 2026-11-27 单机版交付方案定稿 + 开发分支与数据策略

**背景**：面向个人客户（一人一台、本地交付）的安装包 + 激活方案进入落地阶段；本轮只确定方案与仓库/数据策略，未写业务代码。

**方案定稿**：
- 交付形态：本地一键安装 Web 单机版（托盘启动器 + Edge `--app` 独立窗口，默认浏览器回退）；**本版不做 Electron**（后续客户硬性要求桌面感再加壳，骨皮分离）。
- 内置组件：JRE + MySQL + Redis + MinIO（绿色版）；Milvus/Gotenberg 默认关闭。
- 用户体系：**复用现有「个人/企业运行时切换」**（`APP_MODE` + `capabilities` + 服务端守卫），个人版用内置账号后台自动登录，**不额外设计账号/菜单/字典/角色**；个人版界面不开放后台管理。
- 激活：离线 License（非对称签名）+ 机器码多因子绑定，未激活拦截，换绑人工签发。
- 数据库：先内置 MySQL，SQLite 作为后续专项（本版不迁移）。
- 节奏：P0 机器码 POC → P1 激活闭环（后端 + 前端激活页 + 签发工具）→ P2 绿色版一键启动 → P3 Inno Setup 正式安装包。

**开发分支**：
- `main` = `origin/main`（干净，稳定点）。
- `wip/personal-enterprise`（commit `37494bb`）：个人版/企业版、模型配置、Mineru 等既有未提交工作的基线（91 files）。
- `feature/single-machine-license`：单机版交付专用，从上述基线拉出；激活/打包改动只在此分支。
- 重来方式：`git reset --hard 37494bb`，或从 `wip/personal-enterprise` 重拉新分支；不删除基线。

**数据策略（重要）**：
- 业务数据脚本 `wangdao/db/20250627-数据更新-*.sql`（含 7MB 范文）已 `git rm --cached` 移出版本跟踪（本地保留），commit `0052fe5`；**不重写历史**。
- `.gitignore` 新增：`wangdao/db/*数据更新*.sql`、`wangdao/db/seed-data/`。
- 个人客户安装包初始化：**只装「表结构 + 基础初始化」**（复用现有 SQL 与个人/企业切换），**不装范文库/金句库/分类等业务数据**。
- 用户数据（文档/素材/对话）只存用户本机，**不回传**。

**回滚**：
- 数据脚本恢复跟踪：`git add -f wangdao/db/20250627-数据更新-*.sql`，并删除 `.gitignore` 对应两行。
- 分支回退：见「重来方式」。

## 2026-11-26 个人版/企业版改为运行时配置切换（一套前端产物，方法一）

**目标**：取消"个人版需单独构建前端包"的构建期形态，改为后端一个配置值 `APP_MODE` 决定形态；前端只构建一份，启动时读取 `GET /app/info` 后在运行期裁剪，切换形态只需改后端配置并刷新前端。

**后端**：
- `base/config/AppProperties.java`：新增 `capabilities()`，企业版返回 `["ADMIN"]`，个人版返回 `[]`（轻量能力清单，预留细粒度扩展）。
- `controller/sys/AppInfoController.java`：`GET /app/info` 返回值由 `{mode}` 扩展为 `{mode, capabilities}`。
- `resources/application.yml`：新增公共配置段 `app.mode: ${APP_MODE:enterprise}`（dev/prod/test 全部生效；dev 原有同名配置保留）。
- `deploy/docker-compose.yml`：app 服务新增 `APP_MODE: ${APP_MODE:-enterprise}`。
- `deploy/.env.example`：新增 `APP_MODE=enterprise`。

**前端**：
- `src/utils/env.ts`：形态由"每次读 localStorage/构建变量"改为响应式 `appMode` ref + `isPersonalMode` computed；新增 `setAppMode/getAppMode/loadAppInfo`；`loadAppInfo` 幂等，调用 `/app/info` 并写缓存。
- `src/main.ts`：启动时先 `loadAppInfo()` 再 `app.mount`，保证首屏与路由按服务端形态渲染；失败不阻塞（沿用缓存/默认企业版）。
- `src/router/index.ts`：移除 `VUE_APP_MODE === 'personal'` 的构建期分支，`system` + `personal` 路由全量注册；`redirectRouter` 固定为 `['/system']`。law/oa/huadu 等构建变体逻辑保留。
- `src/router/guard.ts`：运行时按 `isPersonalMode` 判断——个人版禁止访问 `/system/**`（跳 `/404`），企业版保留登录后 `/system` 重定向。
- `src/views/layout/components/aiDocHeader.vue`：`isPersonal` 改为直接引用响应式 `isPersonalMode` computed。
- `src/utils/auth.ts`：`removeLoginInfo` 增加清除 `localStorage.APP_MODE`，避免退出后沿用旧形态。

**顺带修复（既有构建阻塞，非本次形态改动引入）**：
- `src/views/aiDoc/outline/index.vue`：`state.form` 补充 `tenderFileName: ''`（此前恢复草稿写入该字段导致 `vue-cli build` 的 TS2339）。
- `src/views/aiDoc/outline/components/step1.vue`：删除多余行首分号（eslint `no-extra-semi`）。

**行为变化（部署/本地）**：
- 个人版不再需要 `npm run build:personal`；统一用一份前端产物，后端设 `APP_MODE=personal` 即为个人版，默认 `enterprise`。
- 本地切换：改 `APP_MODE` 重启后端 → 刷新浏览器即可；无需重新构建前端。完整刷新会重新拉取 `/app/info`。
- `build:personal` 脚本保留兼容（不再影响形态判断）。

**验证**：
- 后端 `mvn -q -DskipTests compile` 通过。
- 前端 `npx vue-cli-service build --dest dist-verify` 通过（DONE Build complete）。
- 静态检索：`isPersonalMode` 仅剩响应式引用、`router` 内无 `VUE_APP_MODE==='personal'`、guard 无残留 request 引用。

**服务端能力守卫（个人版安全边界）**：
- 新增 `base/config/PersonalModeGuardInterceptor.java` + `PersonalModeGuardConfig.java`：`app.mode=personal` 时拦截后台管理接口，返回 `403 {"code":403,"msg":"当前为个人版，不开放后台管理功能"}`；企业版完全放行。用 Spring MVC 拦截器实现，不重复注册、且在 Security 认证之后执行。
- 拦截：`/manage/sys/user`（除 `current/updatePassword/listAll`）、`/manage/sys/role`、`/system/menu`、`/manage/sys/dict`（除 `*/items` 读取）、`/manage/sys/config`、`/manage/sys/operationLog`、`/manage/sys/loginLog`、`/manage/sys/watermark`（除 `getSetting`）、`/manage/sys/apply`。
- 放行：`template / sentence / article / knowledge / files / file-parser / mineru / pdf / model-config`、`/auth`、字典读取、水印读取、当前用户与改密。
- 说明：`/manage/sys/files` 的上传/下载/详情/删除放行（含头像与聊天文件上传），文件管理列表 `pageQuery`、`getByIdList` 拦截。
- 维护文档：`wangdao/docs/personal-mode-admin-api-checklist.md`（新增管理接口时的检查清单与当前拦截/放行清单）。

**注意**：
- 个人版现已具备服务端强制边界；后续新增管理接口需同步加入 `BLOCK_PREFIXES`，否则会默认放行。
- 同一浏览器会话内切换形态请刷新页面；仅重新登录不会重新拉取 `/app/info`。

**回滚**：
- 后端：删除 `application.yml` 的 `app` 段、`docker-compose.yml` 的 `APP_MODE`、`.env.example` 的 `APP_MODE`，还原 `AppProperties.capabilities()` 与 `AppInfoController` 的 capabilities 字段，删除 `PersonalModeGuardInterceptor.java`、`PersonalModeGuardConfig.java`。
- 前端：还原 `env.ts / main.ts / router/index.ts / router/guard.ts / aiDocHeader.vue / auth.ts` 上述改动；`router/index.ts` 恢复 `VUE_APP_MODE === 'personal'` 分支与 `redirectRouter` 三元判断。

## 2026-11-26 关键信息页：导出按钮改主题色并垂直居中；撤回擅自加的字号

**问题**：`信息卡片`右上角「导出」按钮仍是金色底、且文字贴上沿；上一步导出标题里擅自加了 22pt 加粗。

**改动**（`zhitouAssistant/src/views/aiDoc/outline/components/stepExtract.vue`）：
- `.export-btn` 改为 `inline-flex + align-items:center + justify-content:center + line-height:1`，修复 span 为 inline 时 `height` 不生效导致文字靠上的问题。
- 配色由金色（`#C9A227/#FFF9E9`）改回主题色：`var(--el-color-primary)` 填充 + 白字，hover 用 `var(--el-color-primary-dark-2)`。
- 导出 Word 的标题样式表只保留 `text-align:center`，去掉上一版擅自加的 22pt/加粗。

**回滚**：还原 `.info-title .export-btn` 样式与导出 css 字符串。

## 2026-11-26 招标关键信息导出 Word：标题居中

**问题**：关键信息抽取页导出 `招标关键信息.docx` 后，文档标题没有居中。

**改动**：
- `zhitouAssistant/src/views/aiDoc/outline/components/stepExtract.vue`：导出标题改为 `h1 align="center"` + 内联 `text-align:center` + 样式表 `.key-info-title` 三重保障（Word 对 h1 内联对齐支持不稳定）；调用导出时传入 `css`。
- `zhitouAssistant/src/views/aiDoc/docEditor/components/service/utils.ts`：`exportHTMLTextToWord` 新增可选参数 `css`，追加到导出文档的 `<style>` 末尾，仅影响显式传入的调用方（标书审查报告等其他导出不变）。

**回滚**：还原上述两处即可。

## 2026-11-26 修复向导「退出后重新进入仍停在原步骤」

**问题**：上一个改动把向导进度持久化后，从「标书智写」退出、再从菜单进入，会直接被恢复到上次的第四步，而不是文档解析/上传页。

**原因**：`restoreWizard()` 在组件每次挂载时都读取持久化快照，无法区分「浏览器刷新」和「应用内重新进入」。

**改动**：`zhitouAssistant/src/views/aiDoc/outline/index.vue`
- 新增模块级标记 `wizardEnteredInSession`：只有整页加载（F5/重新打开）后的**首次**进入才恢复进度。
- 应用内再次进入向导且 URL 无 `?step=` 时：`clearWizardState()` 清掉旧步骤快照，直接回到 `step1`（文档解析/上传页），并重新开始保存本次进度。
- 上传文件与解析全文的草稿（IndexedDB `meta`）不删除，第一步仍能看到上次的文件，可直接复用解析结果或删掉重传。

**验证**：刷新页面仍停在原步骤；退出向导后再从菜单进入回到第一步；`@vue/compiler-sfc` 编译通过。

**回滚**：删除 `index.vue` 中的 `wizardEnteredInSession` 标记与 `restoreWizard()` 里的重新进入分支即可。

## 2026-11-26 模型配置文案：去掉「回退平台默认配置」表述

**问题**：模型配置页提示「停用全部配置即可回退平台默认配置」，但系统实际没有可用的默认模型（`agent.llm.api-key` 为空），停用后智能体请求只会不可用。

**改动**：
- `zhitouAssistant/src/views/system/llmModelConfig/index.vue`：未启用时的提示改为「当前未启用任何模型配置，请先新增并启用一个模型」；说明改为「同一时间只有一条配置生效，系统不自带默认模型，停用后需要重新启用其他配置」；删除启用中配置的确认文案同步去掉「回退」。
- `wangdao/.../LlmModelConfigController.java`：`disable` 的 `@ApiOperation` 改为「停用模型配置」。

**回滚**：还原上述两个文件的文案即可（无逻辑变更）。

## 2026-11-26 大纲向导刷新保持进度（不再要求重新上传）
 
**问题**：在「关键信息提取 / 大纲生成 / 标书智写」步骤点浏览器刷新后，全部回到第一步且文件、解析全文、抽取结果、大纲全丢，必须重新上传解析。
 
**根因**：
1. `activeStep` 未持久化，只有 URL 带 `?step=` 时才恢复，否则一律回 `step1`。
2. `state.form`（含 extract/extractView/outline 等）只存在内存，仅离开 step2 或 submit 时写入 `sessionStorage.aiDocForm`。
3. 文件与 MinerU 解析全文只由 step1 的 IndexedDB 草稿恢复，非 step1 步骤不会加载草稿。
 
**改动**：
- `outline/components/service/draftStore.ts`：新增 `WIZARD_KEY='wizard'` 与 `BidWizardState{activeStep, form}`，提供 `saveWizardState / loadWizardState / clearWizardState`（与 `meta` 同库 `xingeAiDoc/bid_draft`）；写库前统一 `toPlain()` 做 JSON 深拷贝，避免 Vue reactive 代理对象被 IndexedDB 结构化克隆时报 `DataCloneError`。
- `outline/index.vue`：
  - `activeStep` 初始置空，模板新增「正在恢复上次编辑进度…」占位，恢复完成后才渲染对应步骤。
  - 新增 `restoreWizard()`：步骤优先级 `?step=` → 向导快照 `activeStep` → `step1`；表单 = 向导快照优先、`sessionStorage.aiDocForm` 兜底；目标非 step1 时由页面自己按 `loadDraftMeta + loadDraftBlob` 还原 `page.fileList`（含 raw）与 `parseText/parseBlocks`。
  - 新增 `saveWizard()`/`scheduleSaveWizard()`：切换步骤立即保存，表单深度变化 600ms 防抖保存（剔除 `parseText/parseBlocks`），并在 `beforeunload` 兜底保存一次。
- `outline/components/step1.vue`：
  - `restoreDraft()` 补写 `tenderFileName`，使刷新后「下一步」可直接复用 `parseText`，不再触发重复解析或「文件异常，请重新上传」。
  - `fileUploadChange()` 换文件时额外清空 `extract/extractView/outline/summary/tenderFileName`，避免新文件沿用旧文件的抽取与大纲。
 
**验证**：依次进入四个步骤后按 F5，仍停留在当前步骤，左侧文件、关键信息、大纲、正文均直接回显；`@vue/compiler-sfc` 编译通过。
 
**回滚**：还原上述三个文件；遗留数据可清 `IndexedDB xingeAiDoc`（`bid_draft` store 的 `meta`/`wizard` 键、`bid_files` store）。
 
## 2026-11-26 GI智能问答浮动图标：可拖拽 + 鸽子随鼠标靠近微动

**需求**：右缘「GI智能问答」浮动图标无法移动；希望鼠标靠近时图标里的鸽子朝鼠标轻微移动但不离开原位，呼应“送标书”的意象。

**改动**（`zhitouAssistant/src/views/aiDoc/docEditor/index.vue`）：
- 图标由 `<img src="gi-pigeon.svg">` 改为内联 SVG，拆成三层：气泡外壳、`.gi-pigeon` 鸽子层（无 transform 的外层包裹原有 `translate(17 13) scale(1.16)` 组）、右上角加号徽标。
- 拖拽定位：`mousedown` 记录起点，`mousemove` 更新 `left/top` 并限制在视口内（视口尺寸 - 图标 62×51）；`mouseup` 结束；移动超过 4px 视为拖拽，吞掉紧随的 click，避免误触展开/收起；位置写入 `localStorage.giChatEntryPos`，挂载时恢复并做越界回收。
- 新增 `custom-pos`（改 left/top，去掉 `translateY(-50%)`）与 `dragging`（取消过渡、`cursor: grabbing`）样式；默认位置与 hover 放大行为不变。
- 鸽子跟随：window `mousemove`（`requestAnimationFrame` 节流）计算鼠标到图标中心距离，170px 内按接近度（0~1）设置 CSS 变量 `--pigeon-x/--pigeon-y/--pigeon-r`，最大位移 5px、倾角 8°，超出范围归零；`.gi-pigeon` 用 `transform-box: fill-box` + `transition: transform .18s` 平滑过渡；面板展开时跳过计算。
- 卸载时移除全局 `mousemove/mouseup` 监听。

**验证**：拖动图标可自由移动并在刷新后保持位置；鼠标靠近图标时鸽子朝鼠标轻微倾斜移动，离开后回到原位；点击仍正常展开/收起面板。

**回滚**：恢复 `index.vue` 中该图标模板、setup 内的拖拽/跟随逻辑、对应样式与 return 项。

## 2026-11-26 校对采纳即时写回原文 + 校对按钮主题色

**问题**：
1. 校对结果里点「采纳/全部采纳」只改动了校对预览层，必须再点「校对完成」才整体回写；用户采纳后原文没有立即替换。
2. 右下角「开始校对/重新校对」按钮仍是蓝色渐变，没有跟随主题色。

**改动**：
- `docEditor/components/type/check.vue`：
  - 新增 `applyToEditor(origin, update)`，采纳时直接对 TinyMCE（`tinyEditor`）正文做替换并 `setContent`，原文立即生效；预览层仍通过 `editor/preview/accept`、`editor/preview/acceptAll` 同步高亮。
  - `onAccept` / `onAcceptAll` 采纳时调用 `applyToEditor`。
  - 按钮改为 `:color="getThemeConfig.primaryColor"`，并移除 `.submit .el-button` 里写死的蓝色渐变（它优先级高于 `color` 属性）。
- `docEditor/components/editorCheckPreview.vue`：
  - 「校对完成」按钮同样改用主题色，移除写死的蓝色渐变。
  - `onSubmit` 遍历改为 `Array.from(nodes)` 快照：`nodes` 是实时 HTMLCollection，边遍历边替换会漏节点。

**验证**：开发服务器热更新后，采纳建议应立即在左右两侧同时显示替换结果；按钮为主题绿色 `#00A97F`。

**回滚**：还原上述两个文件的对应改动。

## 2026-11-26 校对 / 标书审查接入自研智能体网关（修复「校对失败」）

**问题**：前端 `check.vue` / `bidReview/result.vue` 仍按原 Dify 契约调用 `/v1/workflows/run`，携带原 Dify AppKey（`app-E6js9KmnMA4YYfk1j4tt4WG1`、`app-nbxfexKWHYuOxTGaV5brreMv`）；自研网关未注册这两个应用，`resolveAppName` 抛 `IllegalArgumentException: 未知的 AppKey`，前端提示「校对失败，请稍后再试」。

**实现**（按原 Dify 行为复刻，前端零改动）：
- `agent/handler/CheckHandler.java`（`name()=check`）：
  - 类型=1 校对项按 `keyword_list` 精确匹配（兼容接口返回的数组与逗号分隔字符串），命中生成 `{type,origin_text,update_text:"***",check_id}`；
  - 类型=0 校对项交 LLM（`agent/prompts/check.txt`），正文去 HTML 标签后按 3 万字符首尾截断；LLM 异常只告警，不阻塞关键词结果；
  - 输出 `outputs.answer = {"element_data":[...]}`（不含 `full_content`，前端按 `origin_text` 自行高亮）。
- `agent/handler/ReviewHandler.java`（`name()=review`）：
  - `dimensions` 非空 → 审查模式，输出 `review_result`（`overview/categories/dimensions[].items[]`，`result` ∈ 符合项/高风险/有风险/缺陷）；
  - `dimensions` 为空 → 得分预估模式，输出 `scoring_result`（`total_full/total_predicted/benchmark_diff/win_rate/advice/score_groups[]`）；
  - 招标、投标正文各截断 2.5 万字符并先删除 Markdown 图片语法；`dimensions` 兼容 JSON 数组、带引号的逗号分隔文本。
- `agent/prompts/check.txt`、`agent/prompts/review.txt`：严格 JSON 输出纪律（无代码围栏、无解释）。
- `application-dev.yml` 的 `agent.apps` 新增 `check`、`review`（沿用原 Dify AppKey 作默认值，可用 `AGENT_APP_KEY_CHECK` / `AGENT_APP_KEY_REVIEW` 覆盖）。

**验证**：`mvn -q -DskipTests package` 通过；重启后网关日志 `应用=8 (已注册 handler=[... check, review ...])`；实测关键词命中（type=1 → `***`）、LLM 错别字（峻工→竣工）、审查模式、得分预估模式四类请求均返回 `succeeded` 且结构可被前端解析。

**回滚**：删除上述 2 个 handler 与 2 个 prompt 文件，移除 `application-dev.yml` 中 `check`、`review` 两项配置，重启后端。

**待办提醒**：线上 `nginx.conf` 的 `location /v1` 仍指向旧 Dify 主机，部署时需改为转发到后端 `/api/v1`。

## 2026-11-26 文档解析接入 MinerU 官方云 API（全类型支持）

**目标**：招标文件解析不再依赖本地 MinerU 容器，统一走 MinerU 官方云 API；覆盖 PDF、Word、PPT、Excel、图片、TXT，所有原本调用 MinerU 的入口同步生效。

**支持格式**：`pdf / doc / docx / ppt / pptx / xls / xlsx / png / jpg / jpeg / jp2 / webp / gif / bmp`（走云 API），`txt / md`（前端本地读取），`html / htm`（先经 Gotenberg 转 PDF）。MinerU 限制：单文件 ≤ 200MB、≤ 200 页；本项目后端 multipart 上限 100MB，故前端提示统一为 100MB。

**后端（`wangdao`）新增**：
- `base/config/MineruProperties.java`：`mineru.api-url / token / model-version / timeout`。
- `service/system/MineruTask.java`、`IMineruService.java`、`impl/MineruServiceImpl.java`：
  - 提交：`POST {api-url}/api/v4/file-urls/batch`（Bearer Token）申请预签名地址 → `PUT` 上传原文件（按文档要求不设置 Content-Type，使用 `HttpURLConnection` + `setFixedLengthStreamingMode`）。
  - 状态：`GET /api/v4/extract-results/batch/{batch_id}`，`done/failed` 映射为 `completed/failed`。
  - 结果：下载 `full_zip_url`，解压取 `.md` 与 `content_list.json`，返回 `{results:{md_content, content_list}}`。
  - 任务表为进程内 `ConcurrentHashMap`，重启后未完成任务需重新上传。
- `controller/sys/MineruController.java`：`/manage/sys/mineru` 下 `POST /tasks`（`@RequestPart("file")` → `{task_id}`）、`GET /tasks/{taskId}`（`{status,error}`）、`GET /tasks/{taskId}/result`。失败经全局异常处理返回 `R.fail`（HTTP 500），前端拦截器提示 `msg`。
- `application-dev.yml` / `application-prod.yml` / `application-test.yml`：新增 `mineru` 配置段，Token 仅从环境变量 `MINERU_TOKEN` 注入。

**前端（`zhitouAssistant`）**：
- `views/aiDoc/outline/components/service/mineru.ts` 重写：所有请求改走 `request`（`/api` 前缀）+ 后端代理；轮询仍为 2s/次、总超时 20 分钟；`txt/md` 直接 `file.text()`；`html/htm` 先 `convertFileToPdf`；其余直接上传云解析；保留 `extractMarkdown/extractContentList` 兼容多种返回结构。
- 上传入口格式扩展（同一套 accept）：`outline/components/step1.vue`、`bidReview/index.vue`；`bidReview` 单文件上限由 150MB 调整为 100MB，与后端一致；同步修正 step1 文案（原写 15MB）。
- `docEditor/index.vue` 的素材/图片 OCR 未改代码，复用 `parseFileWithMineruFull`，自动获得云解析能力。

**启动**（目录 `wangdao`，Token 只在命令行环境变量中）：
```powershell
$env:MINERU_TOKEN='<你的 MinerU Token>'
java -jar target\wangdao-0.1-SNAPSHOT.jar --spring.profiles.active=dev --app.mode=personal --server.port=8082
```

**验证**：`mvn -q -DskipTests compile` 通过；前端个人版构建通过（0 error）。云 API 实际解析需配置 Token 后联调。

**回滚**：删除上述 5 个后端新类与 3 个 `application-*.yml` 的 `mineru` 段；`mineru.ts` 还原为原本地 MinerU 地址调用；`step1.vue` / `bidReview/index.vue` 还原 accept 与文案。

## 2026-11-26 标书上传解析刷新恢复 + 智能体包归并 + Dify 旧对接清理

### 1. 刷新后无需重新上传（P1：IndexedDB 恢复）

**问题根因**：上传文件列表只存在于 `step1.vue` / `outline/index.vue` 的组件响应式状态中，刷新即销毁；`index.vue` 的 `cacheForm()` 只持久化 `form`（且剔除 `parseText/parseBlocks`），未持久化 `fileList`；更关键的是列表项里的 `raw` 是浏览器 `File` 对象，JSON 无法序列化，而 MinerU 解析强依赖 `raw`。

**改动**：
- 新增 `zhitouAssistant/src/views/aiDoc/outline/components/service/draftStore.ts`：基于 localforage（IndexedDB）分别存储草稿元数据（`bid_draft`）与原始文件 Blob（`bid_files`）。
- `step1.vue`：新增文件时保存 raw 到 IndexedDB 并清空旧解析结果；`fileList` 变化（防抖 400ms）持久化元数据；`parseText/parseBlocks` 变化持久化解析结果；`onMounted` 调 `restoreDraft()` 恢复文件与解析全文，并回传父组件。
- `parseBidFile()` 增加复用分支：解析全文已存在且文件名一致时直接复用，跳过 MinerU 重复解析。
- 删除文件时同步清理对应 Blob，避免 IndexedDB 持续增长。

**回滚**：删除 `draftStore.ts`；还原 `step1.vue` 的 import、持久化 watcher、`restoreDraft`、`fileUploadChange` 与 `parseBidFile` 片段。

### 2. 提示词与智能体归并到同一包

- 前端新增 `zhitouAssistant/src/agent/`，迁移并删除原文件：
  - `views/aiDoc/outline/components/service/api.ts` → `agent/api.ts`
  - `.../service/messages.js` → `agent/messages.js`
  - `.../service/workflow.js` → 已无引用，直接删除
  - `utils/agentTask.ts` → `agent/task.ts`
  - `utils/header.ts` 中的 9 个智能体应用 ApiKey 抽到 `agent/apiKeys.ts`
- 约 20 处 import 改为 `@/agent/...`（step1、stepOutline、stepExtract、step5、docEditor/index、editor、giChatPanel、check、printList、paragraph、bidReview/result、analysisFiles、router/guard）。
- 后端包已归并（`com.grgbanking.wangdao.agent`），本次将提示词模板由 `resources/prompts/` 移至 `resources/agent/prompts/`，同步修改 `PromptStore` 的 classpath 匹配与 `application-dev.yml` 的 `prompt` 路径、`AgentProperties` 注释。

**回滚**：将文件移回原路径并还原 import；后端资源目录移回 `resources/prompts` 并还原 `PromptStore` 与 yml。

### 3. 清理不再需要的 Dify 旧对接（保留内置兼容层）

- 前端删除：
  - `views/aiDoc/outline/components/step4.vue`、`views/aiDoc/outline/index11.vue`（旧版向导，已无路由引用）
  - `step1.vue` 中 4 个废弃 Dify 函数（`runWorkflows/runChatMessage/runRequireChat/getChatMessage`）及对应 import、注释调用。
  - `utils/header.ts` 中旧签名鉴权（`agentID/accessKey/SecretKey/getUuid/sign/Apikey`）与未使用的 `DifyOutlineApikey/DifyRequireApikey/DifyApiKey/DifyApiKeyCon/DifyStepApiKey`。
  - 项目根 `.tmp-style-backup/` 临时备份目录。
- 保留（重要）：后端 `agent` 包内的 Dify 协议兼容层（`/v1/workflows/run`、`/v1/chat-messages`、`/v1/files/upload`、handlers、event、security 放行）。前端仍按该协议调用，删除会导致标书流程不可用。
- 未删除（仍在使用，需单独立项评估）：`service/kb/DifyKnowledgeClient`（知识库同步外部 Dify Dataset，`KbNodeServiceImpl` 调用）、`WriteAIServiceImpl` 的 `ai_write_modify_url` 直连逻辑（前端 `/api/write/ai/modify` 仍在用）。

**回滚**：`git checkout` 对应前端文件；后端本次未删除业务类，仅移动资源目录。

## 2026-11-26 个人版/企业版形态切换

**目标**：同一套源码通过部署形态 + 前端入口裁剪区分个人版/企业版；个人版不开放后台管理，仅保留业务功能、密码修改、模型配置。

前端改动（`zhitouAssistant`）：
- `src/router/modules/personal.ts`（新增）：个人版 `/personal/modelConfig` 路由，复用 `views/system/llmModelConfig/index.vue`。
- `src/router/index.ts`：`process.env.VUE_APP_MODE === 'personal'` 时不导入 `system` 路由，个人版只挂 `whiteList + personal + defaultRouter + aiDocRouter`；`redirectRouter` 个人版为空。
- `src/utils/env.ts`：新增 `APP_MODE_KEY = 'APP_MODE'`、`isPersonalMode()`（优先 localStorage 运行时值，回退 `VUE_APP_MODE`）。
- `src/router/guard.ts`：登录后首次进入调用 `GET /app/info`，把后端形态写入 `localStorage.APP_MODE`。
- `src/views/layout/components/aiDocHeader.vue`：个人版头像菜单显示“模型配置”，`isAdmin` 在个人版固定 false。
- `package.json`：新增 `serve:personal`、`build:personal`、`build:personal:windows`。

后端改动（`wangdao`）：
- `base/config/AppProperties.java`（新增）：`app.mode`，默认 `enterprise`。
- `controller/sys/AppInfoController.java`（新增）：`GET /app/info` 返回 `{mode}`。
- `base/security/config/SecurityConfig.java`：`/app/info` 加入 permitAll。
- `resources/application-dev.yml`：新增 `app.mode: ${APP_MODE:enterprise}`。
- 已删除 `PersonalModeGuardFilter`（用户要求：不做后端 403 拦截，只在界面隐藏入口）。

**回滚方式**：删除上述新增文件；还原 `router/index.ts`、`utils/env.ts`、`guard.ts`、`aiDocHeader.vue`、`package.json`、`SecurityConfig.java`、`application-dev.yml` 对应片段。

**验证结果**：后端 `/api/app/info` 返回 `{"mode":"personal"}`；登录页 `login_verify_type=1`，点击登录弹出拼图滑块验证。

## 2026-11-26 模型配置页字段调整

文件：`zhitouAssistant/src/views/system/llmModelConfig/index.vue`

- 移除“透传参数”（表单、`validateExtra`、提交 `extra` 字段、接口 `extra` 字段）。
- “API Key”改为始终必填（新增/编辑都校验），编辑时 placeholder 改为“请输入 API Key”。
- “最大 Token”保留（列表列、表单、`maxTokens` 提交字段）。

**回滚方式**：`git checkout -- zhitouAssistant/src/views/system/llmModelConfig/index.vue`，或按上述三点反向恢复。

## 2026-11-26 标书智写浮动入口改为“信鸽内涵”机器人

文件：`zhitouAssistant/src/views/aiDoc/docEditor/index.vue`

- 右缘浮动入口 `gi-chat-entry` 由“气泡 + 线性鸽子”改为方块（voxel）风桌面机器人：玉青渐变圆形底 + 金色细环，显示器头（屏内白色“飞信”信封 + 双翼 + 火漆，取信鸽传书之意）、方块冠羽、白色机身 + 金色腰线、肩后阶梯鸽翼、笔记本屏盖（金色火漆鸽纹）+ 底座与桌面投影。
- 入口尺寸 62×51 → 64×64（圆形），拖拽/点击/展开隐藏逻辑不变（`offsetWidth/offsetHeight` 自适应）。
- 动效：整体呼吸浮动（`.gi-bob`）、左右鸽翼轻微振翅（`.gi-wing-l/.gi-wing-r`，hover 加快）、鼠标靠近时沿用原 `--pigeon-x/y/r` 位移响应。
- tooltip 文案 `GI智能问答（可拖动）` → `信鸽问答（可拖动）`。
- 未新增版本号、未改接口与其他页面。
- 说明：用户上传的“显示器头体素小人坐在绿色笔记本前”截图形象不在当前源码中，本次按该造型 + 信鸽内涵自行绘制。

**回滚方式**：`git checkout -- zhitouAssistant/src/views/aiDoc/docEditor/index.vue`（或按上述还原 SVG 与 `.gi-chat-entry` 样式）。

## 2026-11-26 密码修改安全修复：旧密码不显明文 + 改密后强制重新登录

文件：
- `zhitouAssistant/src/views/layout/components/Password.vue`
- `wangdao/src/main/java/com/grgbanking/wangdao/service/system/impl/SysUserServiceImpl.java`
- `wangdao/src/main/java/com/grgbanking/wangdao/base/security/handle/LogoutSuccessHandlerImpl.java`
- `wangdao/src/main/java/com/grgbanking/wangdao/base/security/utils/TokenUtil.java`

- 前端：旧密码输入框 `type="text"` → `type="password" show-password`（不再明文显示）；改密成功后提示“密码已修改，请重新登录”，关闭弹窗并 `removeLoginInfo()` + 跳转 `/login`。
- 后端：`updatePassword` 更新密码成功后调用 `tokenUtil.delLoginUserByUserId(userId)` 删除 Redis 会话 `login_tokens:{userId}`，同账号所有端立即失效（需重新登录）。
- 修复 `TokenUtil.delLoginUser(String token)` 的设计缺陷：原实现把 JWT 串拼进 Redis key，导致退出登录删不掉真实会话；改为 `delLoginUserByUserId(String userId)`，`LogoutSuccessHandlerImpl` 同步按 `loginUser.getUser().getId()` 删除。
- 未改接口路径/请求方式，未改密码正则，未动 `passwdPlaintext` 明文存储、admin 重置密码与查看密码等其余链路（后续如需再改另行评估）。

**回滚方式**：`git checkout -- zhitouAssistant/src/views/layout/components/Password.vue wangdao/src/main/java/com/grgbanking/wangdao/service/system/impl/SysUserServiceImpl.java wangdao/src/main/java/com/grgbanking/wangdao/base/security/handle/LogoutSuccessHandlerImpl.java wangdao/src/main/java/com/grgbanking/wangdao/base/security/utils/TokenUtil.java`。

## 2026-11-26 修复「标书页面点返回直接回到登录页（像被退出系统）」

文件：`zhitouAssistant/src/views/layout/components/aiDocHeader.vue`

- 现象：在标书智投/标书智写页面点左上角“返回”，确认后直接停在登录页，看起来像被退出登录。
- 根因：登录成功后 `router.push('/aiDoc/generateOutline')`，浏览器历史上一页就是 `/login`；`exitTo()` 用 `router.back()` 回退时正好退回登录页。token 实际未被清除。
- 修复：`exitTo()` 增加不安全回退目标判断（`/`、`/login`、`/autoLogin`、`/404`、`/docEditorDebug`），命中时改为跳转 `/aiDoc/myFiles`（我的文档），不再退到登录页。
- 未改动退出登录逻辑、密码修改逻辑与后端接口；docEditor 的返回（回招标文件解析）与其他页面返回行为不变。

**回滚方式**：`git checkout -- zhitouAssistant/src/views/layout/components/aiDocHeader.vue`。

## 2026-11-26 修复「退出登录后重新进入，标书智写里还挂着上次上传的文件」

文件：
- `zhitouAssistant/src/utils/auth.ts`
- `zhitouAssistant/src/views/aiDoc/outline/components/service/draftStore.ts`
- `zhitouAssistant/src/views/layout/components/Password.vue`、`aiDocHeader.vue`、`systemHeader.vue`
- `zhitouAssistant/src/views/wangdao/wangdaoModel/component/Header.vue`、`zhitouAssistant/src/views/wudaoAssistant/wudaoAssistantModel/component/Header.vue`、`zhitouAssistant/src/views/wangdao/Home/index.vue`

- 现象：退出登录后重新登录进入标书智写，第一步仍显示上次上传的 PDF（文件名 + 大小 + 删除按钮）。
- 根因：上传文件/解析结果/向导进度持久化在浏览器 IndexedDB（`xingeAiDoc` 的 `bid_draft`、`bid_files`），另有 `sessionStorage` 的 `aiDocForm`、`aiDocFile`；退出登录只清了 token 与用户信息，草稿没清，step1 挂载时会从草稿恢复文件列表。
- 修复：`removeLoginInfo(clearDraft = false)` 增加可选清草稿；主动退出登录（各端 Header 的“退出”）、改密强制下线时传 `true`，清空 IndexedDB 草稿 + 向导进度 + `aiDocForm`/`aiDocFile`。token 过期/401 等被动失效保持原样（不清草稿，重新登录后可继续）。
- 刷新页面/误关标签页恢复进度的能力不变（这两种情况不会走 `removeLoginInfo`）。

**回滚方式**：`git checkout -- zhitouAssistant/src/utils/auth.ts zhitouAssistant/src/views/aiDoc/outline/components/service/draftStore.ts zhitouAssistant/src/views/layout/components/Password.vue zhitouAssistant/src/views/layout/components/aiDocHeader.vue zhitouAssistant/src/views/layout/components/systemHeader.vue zhitouAssistant/src/views/wangdao/wangdaoModel/component/Header.vue zhitouAssistant/src/views/wudaoAssistant/wudaoAssistantModel/component/Header.vue zhitouAssistant/src/views/wangdao/Home/index.vue`。

## 2026-11-26 登录安全验证滑块背景加深（避免过于浅淡找不到）

文件：`zhitouAssistant/src/components/gVerify.vue`

- 滑块轨道背景 `#F5FCF9`（近白）→ `#DFF6EE`，边框 `#D8EEE7` → `#9FDCC8`，浅色背景下能清楚看出滑动区域。
- 滑动中遮罩 `#E5FBF3→#D9F8EE` → `#CFF3E6→#BEEFDF`，成功态 `#D9F8EE/#B9ECDC` → `#BEEFDF/#8FD5BE`，保证拖动/成功后填充色始终比轨道更深，状态不出现“越滑越浅”。
- 只改颜色，未改滑块尺寸、文案、验证逻辑与成功率参数。

**回滚方式**：`git checkout -- zhitouAssistant/src/components/gVerify.vue`。

## 2026-11-26 恢复标书智写第一步「拖拽上传」能力

文件：`zhitouAssistant/src/components/gBtnUpload.vue`、`zhitouAssistant/src/views/aiDoc/outline/components/step1.vue`

- 现象：上传区文案写着“将招标文件拖拽到此处或点击上传”，但实际拖不动，只有点击上传可用。
- 根因：上传区改版后改用自定义 `#main` 插槽，而 `g-btn-upload` 原来只在 `drag=false` 时渲染插槽，`drag` 也没传给 `el-upload`，导致 Element 的拖拽容器（`el-upload-dragger`）根本不渲染，拖拽事件未绑定。
- 修复：
  - `gBtnUpload.vue`：有 `#main` 插槽时优先渲染，`drag=true` 时也保留自定义内容（由 `el-upload-dragger` 接管拖拽）；无插槽且 `drag=true` 的原有通用拖拽框行为不变，其他页面不受影响。
  - `step1.vue`：上传区增加 `:drag="true" :multiple="true"`；清除 `el-upload-dragger` 默认内边距/虚线边框/背景/`text-align:center`（否则标题、说明被强制居中，而按钮行仍是左对齐，导致排版错位），保持原设计；拖入文件时显示主题色内描边反馈。拖拽与点击走同一条 `fileChange` 链路（大小校验→存草稿→上传解析）。
- 未改：上传卡片视觉、点击上传、文件校验规则、解析流程、`g-analysis-files` 文件列表。

**回滚方式**：`git checkout -- zhitouAssistant/src/components/gBtnUpload.vue zhitouAssistant/src/views/aiDoc/outline/components/step1.vue`。

## 2026-11-26 模型配置弹窗：API Key 回显脱敏值 + 温度/最大 Token 增加范围校验

文件：`zhitouAssistant/src/views/system/llmModelConfig/index.vue`

- API Key：编辑时输入框为空且必填，用户看不到已保存的 Key。现在编辑打开时以占位提示展示后端返回的脱敏值（如 `sk-****abcd`），输入框仍为 `type="password" show-password`；留空保存即沿用原 Key（后端 `updateById` 已有空值保留逻辑），仅新增时必填。
- 最大 Token：原来只有 `min=1`、没有上限，可无限输入。现在限制 1～200000 的整数，并加表单校验与范围提示。
- 温度：控件已有 0～2 的 min/max，但缺少校验与提示，输入过程中无约束感。现在补充 0～2 校验规则与“取值范围 0～2”提示，超范围无法保存。
- 未改后端接口、未改列表展示、未改启用/停用/测试连接/删除逻辑。

**回滚方式**：`git checkout -- zhitouAssistant/src/views/system/llmModelConfig/index.vue`。

## 2026-11-26 标书智写：返回/退出后再次进入不再残留上次文件

文件：`zhitouAssistant/src/router/guard.ts`、`zhitouAssistant/src/views/aiDoc/outline/components/service/draftStore.ts`

- 现象：在招标文件解析页上传 Word 后点左上角“退出/返回”，回到“我的文档”，再次进入标书智写时上传区仍挂着上次的 Word；再传 PDF 就变成两个文件。
- 原因：上次只让“退出登录”清本地草稿；页面内的“退出/返回”只是路由跳转（`exitTo` → `/aiDoc/myFiles`），没有清 IndexedDB 草稿与 `aiDocForm`/`aiDocFile`，再次进入时 step1 从草稿恢复了文件。
- 修复：`draftStore.ts` 新增 `clearBidDraftOnExit()`；`guard.ts` 的 `afterEach` 在“离开 `/aiDoc/generateOutline` 且目标不是 `/aiDoc/docEditor`”时调用它。进入标书智写编辑器属于正常流程，不清；刷新页面不走路由钩子，仍可恢复进度。
- 未改：退出登录逻辑、草稿写入逻辑、上传解析逻辑、docEditor 返回解析页的行为。

**回滚方式**：删除 `guard.ts` 中的 `clearBidDraftOnExit` 导入与 `afterEach` 内的判断，并删除 `draftStore.ts` 的 `clearBidDraftOnExit` 方法。

## 2026-11-26 招标文件上传：PDF 不再触发“仅支持 .docx、.doc”异常提示

文件：`zhitouAssistant/src/views/aiDoc/outline/components/step1.vue`

- 现象：上传 PDF 招标文件能正常解析，但右上角弹出“异常：仅支持 .docx、.doc 格式的招标文件”。
- 原因：解析走 MinerU（支持 PDF/Word/Excel/PPT/图片/TXT），而解析成功后会额外调用“投标文件模板抽取”接口 `/write/doc/bidTemplate/extract`；该接口在 [BidTemplateExtractServiceImpl.java](file:///d:/DevRoot/DevProject/Project/wangdao/src/main/java/com/grgbanking/wangdao/service/write/impl/BidTemplateExtractServiceImpl.java#L89) 里只允许 docx/doc（按 Word 样式与章节结构重建模板），PDF 请求被拒绝并弹出异常。主流程本身未受影响。
- 修复：非 docx/doc 文件跳过模板抽取调用（`bidTemplateFile` 置空），PDF 解析流程不变，编辑器侧本就有“模板抽取失败回退原抽取路径”的兜底。
- 未改：MinerU 解析链路、模板抽取接口与后端口径、Word 文件的模板抽取行为。

**回滚方式**：恢复 `step1.vue` 中无条件的 `extractBidTemplate(...)` 调用。

## 2026-11-26 关键信息提取/大纲页：三栏支持拖动调整宽度

文件：`zhitouAssistant/src/views/aiDoc/outline/components/stepOutline.vue`

- 需求：左（招标文件/关键信息）、中（响应依据）两栏宽度固定（34% / 260px），中间卡片文字被挤成多行，用户希望能左右拉伸。
- 实现：在“左|中”“中|右”之间各加一条拖拽手柄（10px 热区、用负边距抵消，栏间距仍为 16px）；左栏 22%～50%、中栏 220～420px，且始终为右栏保留 ≥320px；拖动结束时把“左栏百分比 + 中栏像素”存入 `localStorage`（`aiDocOutlineCols`），双击手柄复位；窗口宽度 <1280px 自动禁用拖拽并退回原固定比例。
- 联动：拖拽过程中用 `requestAnimationFrame` 节流重算原文↔评分项↔大纲的虚线/锚点坐标（复用原 `updateLines`），避免栏宽变化后连线错位。
- 未改：三栏内的数据结构、大纲生成/抽取接口、虚线联动算法本身、其他页面布局。

**回滚方式**：删除 `stepOutline.vue` 中两处 `.col-resizer` 节点、`cols/leftPanelStyle/midPanelStyle/startResize/resetResize` 相关脚本与样式，以及 `left-panel`/`mid-panel` 上的 `:style` 绑定。

## 2026-11-26 标书智写浮动入口：去掉圆形徽章底，仅保留机器人

文件：`zhitouAssistant/src/views/aiDoc/docEditor/index.vue`

- 按反馈移除入口的“玉青色圆形底 + 金色细环 + 左上高光”及配套的 `giBadge`/`giGloss`/`giBadgeShadow` 定义，只保留信鸽机器人本体（显示器头、信封屏、鸽翼、金腰线、笔记本与桌面投影）。
- 未改：机器人内部结构与动画（呼吸浮动、振翅、跟随鼠标）、拖拽定位、尺寸（64×64）、tooltip 与点击行为。

**回滚方式**：恢复被删除的 `defs` 渐变/滤镜与 `<g filter="url(#giBadgeShadow)">` 三个 `<circle>`。

## 2026-11-26 标书智写：修复"生成内容刷新后消失"（正文未落库 + 详情失败静默）

文件：
- `zhitouAssistant/src/views/aiDoc/docEditor/components/editor.vue`
- `zhitouAssistant/src/views/aiDoc/docEditor/index.vue`

- 现象：正文生成完成后刷新页面，左侧目录还在、右侧正文空白。
- 原因：正文只存在编辑器内存里，落库仅依赖"生成结束那一次自动保存"；该次保存失败或未触发时，刷新会按 URL 的 `docId` 去后端读详情，读到空内容即空白。目录还有一份会话缓存（`aiDocForm`），所以出现"目录在、正文没了"。另外 `getArticleData` 没有 `.catch`，详情请求失败时静默留白，无任何提示。
- 修复：
  1. `editor.vue` 增加内容变化防抖静默保存：`state.form.editor` 或文档状态变化后 8 秒无改动、且状态为 `end/error` 时调用 `saveDoc(true)`（不弹"保存成功"，生成中 start/progress 不触发，避免流式高频写库）；`onUnmounted` 清理定时器。
  2. `saveDoc(silent = false)`：默认行为不变，仅自动保存时不弹提示。
  3. `index.vue` 的 `getArticleData` 补 `.catch`：详情加载失败时提示"文档加载失败，请刷新页面重试"，不再静默空白。
- 未改：生成/流式渲染逻辑、保存接口与入参、目录同步、自动保存（生成结束）原有触发条件。

**回滚方式**：删除 `editor.vue` 中 `autoSaveTimer` 相关 watch 与 `onUnmounted` 清理，`saveDoc` 去掉 `silent` 参数恢复无条件提示；删除 `index.vue` `getArticleData` 末尾的 `.catch` 分支。

## 2026-11-26 标书智写：修复"退出编辑器再进入内容消失"（每次都新建空文档）

文件：
- `zhitouAssistant/src/views/aiDoc/docEditor/index.vue`
- `zhitouAssistant/src/views/aiDoc/outline/components/step1.vue`

- 现象：生成内容后刷新页面正文还在；点"退出"回到向导再进入编辑器，正文就没了（左侧目录仍在）。
- 原因：刷新时 URL 带 `?docId=`，`getArticleData` 从后端回填正文；而"退出→再进入"是向导重新 `push('/aiDoc/docEditor')`，URL 没有 `docId`，走的是"新建文档"分支，于是拿到一份空文档，目录则来自会话里的 `aiDocForm` 缓存 → 看起来像"退出后内容被清掉"。
- 修复：
  1. `docEditor` 新建文档成功后，把 `docId` + "标书指纹"写入 `sessionStorage`（`aiDocDocCache`）；再次从向导进入且 URL 无 `docId` 时，若指纹一致则复用该文档（`router.replace` 补 `docId` + 调 `getArticleData` 回填），不再新建。
  2. 指纹 = 标书标题 + 上传文件指纹 + 大纲长度；`step1.vue` 在文件列表变化时写入 `form.fileSign`（文件名+大小），因此**换文件或重新生成大纲后会新建文档**，不会串用旧正文。
  3. 缓存文档已不存在导致详情加载失败时，清空缓存并提示"文档加载失败，请刷新页面重试"。
- 未改：生成/流式逻辑、保存接口、目录联动；`from`（模板）与 `?docId=`（历史文档）两条既有入口逻辑不变。

**回滚方式**：删除 `docEditor` 中 `DOC_CACHE_KEY/getBidFormKey/readDocCache/writeDocCache` 及 `initArticle` 的复用分支，删除 `step1.vue` 中 `fileSign` 赋值。

## 2026-11-26 标书智写：按用户要求撤回"生成内容保存/退出恢复"相关改动

- 撤回范围：
  1. `docEditor/components/editor.vue`：移除 8 秒防抖静默自动保存、`saveDoc(silent)` 参数（恢复"每次保存都提示保存成功"）、`onUnmounted` 中的定时器清理。
  2. `docEditor/index.vue`：移除 `aiDocDocCache` 文档复用（`DOC_CACHE_KEY/getBidFormKey/readDocCache/writeDocCache`、`initArticle` 复用分支与 `writeDocCache` 调用）、`getArticleData` 的 `docIdArg` 参数、详情失败的 `.catch` 提示。
  3. `outline/components/step1.vue`：移除 `updateFormFiles` 中的 `form.fileSign` 文件指纹。
- 结果：编辑器恢复为本次修改前的行为——生成结束保存一次、手动保存、刷新走 `?docId=` 回显、从向导再次进入新建文档。
- 以下改动保留（与"生成内容保存"无关）：登录/退出清理草稿、三栏拖拽、浮动入口去圆底、头像与其它页面改动。

**回滚方式**：如需恢复本次撤回的能力，按前两条 2026-11-26 记录重新应用即可。

## 2026-11-26 标书智写：恢复"生成内容保存/退出恢复"改动（撤销上一条撤回）

- 原因：撤回后从向导再次进入编辑器会新建空文档，正文不恢复，编辑器工具栏（撤销/格式/插入表格等）在空文档下不可点，看起来像"功能全部失效"。
- 处理：重新应用上一条撤回前的三处改动：
  1. `editor.vue`：内容/状态变化后 8 秒防抖静默保存（`end/error` 才存）、`saveDoc(silent)`、卸载清理定时器。
  2. `docEditor/index.vue`：`aiDocDocCache` 文档复用（同一份标书退出再进入恢复同一文档）、`getArticleData(docIdArg)`、详情失败 `.catch` 提示。
  3. `step1.vue`：`form.fileSign` 文件指纹（换文件后不复用旧文档）。
- 说明：上述两条记录互为回滚关系，最终生效状态 = 本次记录。

## 已知问题与排查

- **文档解析提示 Network Error**：前端 `views/aiDoc/outline/components/service/mineru.ts` 直连 `/mineru` 代理到 `127.0.0.1:8000`；MinerU 未启动时 axios 抛 `Network Error`，页面直接展示 `error.message`。根因是 Docker Desktop 未运行、`ai-stack` 容器未启动，不是前端逻辑缺陷。
  - 处理（2026-11-26）：启动 Docker Desktop → `D:\DevRoot\Tools\ai-stack` 下 `docker compose up -d mineru gotenberg`；验证 `http://127.0.0.1:8000/docs`、`http://127.0.0.1:13000/health` 均 200。
  - 注意：Docker Desktop 需用 `explorer.exe` 启动或 `docker desktop start`，从自动化会话直接 Start-Process 启动会随命令结束被回收。
  - `docker compose up -d` 全量启动会因 quay.io 镜像 401 失败（etcd/milvus/milvus-minio），Milvus 相关功能暂不可用；MinerU/Gotenberg 已有本地镜像，可单独启动。
- 后端启动时 MinIO(9000)、Milvus(19530) 连接失败告警同属上述原因，只影响文件存储与向量检索，不影响登录。业务 MinIO 本地启动脚本：`D:\DevRoot\Tools\MinIO\start-minio.bat`。

## 2026-11-28 macOS 版打包：GitHub Actions 链路打通 + 内置组件修复

- **根因（排队 8 小时）**：GitHub Actions 的 macos-13 / macos-14 runner 在 2026 年已退役，只剩 macos-15 / macos-26（arm64）；任务一直 queued 不是排队，而是没有匹配的机器。改用 macos-15 后 3 秒内分配。
- **MinIO**：官方已归档开源版，dl.min.io 全部返回 410，改用 GitHub Releases：minio.darwin-arm64.RELEASE.2025-09-07T16-13-09Z。
- **MySQL**：mysql-8.0.35/8.0.36-macos13-x86_64 不存在（404），改用 mysql-8.0.36-macos14-arm64.tar.gz。
- **Redis**：不再拷 Homebrew 版（依赖 /opt/homebrew 动态库，客户机没有 brew 会启动失败），改为源码编译 make MALLOC=libc BUILD_TLS=no，只依赖 macOS 系统库。
- **双击启动器**：新增 SmartInvest.app（启动服务 → 等待 8082 就绪 → 打开浏览器）；pkg 的 postinstall 做去隔离属性 + ad-hoc 签名。
- **卸载**：新增 卸载 SmartInvest.command（停服务 + 删程序 + 删本地数据）。
- **敏感信息抽离**：MINERU_TOKEN 从源码移除，构建时由仓库变量 ars.MINERU_TOKEN 注入 payload/config.env（644）；pplication-dev.yml 的 MySQL 默认密码置空。
- **产物**：SmartInvest.pkg（arm64，Apple Silicon 原生；Intel Mac 需另出 x86_64 包）。
- **回滚**：git revert 对应 commit；payload/、config.env、pkgroot/ 均已在 .gitignore。