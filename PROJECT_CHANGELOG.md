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

## 2026-11-29 P34 macOS 包仅保留个人运行所需

- macOS workflow 继续使用 `--mode personal` 构建前端，企业后台路由不会进入个人包。
- 后端 jar 在 macOS payload 中移除 gRPC 传输层和 MySQL 驱动；personal 模式不启动 MySQL/MinIO，使用 SQLite。
- 保留 Milvus SDK 仅因企业版写入服务在编译期直接引用其类型；个人运行时 `MILVUS_ENABLED=false`，不连接 Milvus。要做到完全移除 Milvus SDK，需要拆分企业版写入服务。
- 已核对 GitHub 仓库 `123456kkjj/SmartInvest`：2026-11-28 的 run 46103288136 成功产出 `SmartInvest-macOS`（约 558MB），但该产物是旧 MySQL/MinIO 版本；当前 SQLite 改动尚未推送触发。

## 2026-11-29 P33 macOS 构建链路切换到 SQLite

- `wangdao/deploy/macos/init-db.sh`：改为复制 `payload/db/app.db` 到 `~/Library/Application Support/SmartInvest/data/app.db`，不再初始化 MySQL。
- `wangdao/deploy/macos/start-services.sh`：改为 SQLite profile、本地文件目录、本地授权目录和 Redis，不再启动 MySQL/MinIO，显式设置 `MILVUS_ENABLED=false`。
- 新增 `wangdao/deploy/macos/db/app.db` 当前 SQLite seed。
- `.github/workflows/macos-build.yml`：
  - 在 macOS runner 上构建个人版前端和后端 jar；
  - payload 使用 macOS JRE、SQLite seed、Redis 源码编译；
  - 移除 MySQL/MinIO 下载和启动；
  - 继续用 `build-pkg.sh` 生成 `SmartInvest.pkg`。
- 说明：当前执行环境是 Windows，没有 `pkgbuild` 和 macOS runner，所以不能在本机生成可验证的 `.pkg`；需要在 macOS 或 macOS CI 上执行这条流水线。

## 2026-11-29 P32 MinerU 瞬时 DNS 重试

- 10:30 的 `UnknownHostException: mineru.net` 发生在提交 MinerU 上传地址阶段；当前 DNS 已可解析（CNAME → mineru.org.cn），`curl https://mineru.net` 返回 200；同一文件在 10:31 重试后成功，说明是瞬时网络/DNS问题，不是本次依赖裁剪引起。
- `MineruServiceImpl` 增加连接级异常重试：最多 3 次，间隔 1.5s/3s；只重试 `ResourceAccessException`，HTTP 业务错误和任务提交成功后的流程不重试，避免重复提交。
- 最新安装包：`installer/output/SmartInvestSetup.exe`，149.1MB。

## 2026-11-29 P31 个人版依赖裁剪

- 新增 `trim-jar.ps1 -Personal`：在 Windows 个人安装包中移除 gRPC 传输层和 MySQL 驱动，共 9 个 jar，约 12.7MB。
- 保留 Milvus SDK：`MilvusService`、`MilvusSentenceImpl`、`WriteArticleServiceImpl`、`WriteSentenceServiceImpl` 在编译期直接引用 Milvus 类型，直接删 jar 会导致 Spring 启动 `NoClassDefFoundError`；个人版运行时通过 `MILVUS_ENABLED=false` 禁用，不会连接 Milvus。
- 验证：裁剪后的 jar 单独启动成功，`/api/app/info`、自动登录、知识库列表、Embedding 配置列表均返回 200；`Milvus disabled` 日志正常。
- JRE：当前 runtime 已经是 22 模块的 `jlink` 产物（44.19MB），再次用相同模块/`--include-locales=zh,en` 生成尺寸相同，没有安全且明显的进一步裁剪空间。
- 结果：jar 145.82MB → 133.09MB；安装包 160.5MB → 149.1MB。
- 注意：个人包移除 MySQL 驱动后，旧 MySQL 数据的一次性迁移不再由该安装包完成；当前 SQLite 用户不受影响，需要迁移旧库时使用带驱动的企业包/迁移包。
- 最新安装包：`installer/output/SmartInvestSetup.exe`，149.1MB。

## 2026-11-29 P30 已激活直接进入 + 无终端闪烁启动

- 授权路由：
  - 删除个人版“每个新浏览器会话必须先经过激活页”的 `licenseEntryAcknowledged` 拦截；
  - 已激活/开发模式直接进入业务页；TRIAL/EXPIRED/INVALID 仍由授权守卫跳转激活页；
  - 激活页仍保留，用于首次激活、续期和查看机器码。
- Windows 启动：
  - 桌面快捷方式和安装完成启动改为 `wscript.exe -> launcher.vbs -> launcher.ps1`；
  - `launcher.ps1` 保持“后端已就绪直接打开”的逻辑，WScript 隐藏窗口避免 PowerShell 黑框闪一下。
- 验证：
  - 新浏览器无 sessionStorage 访问 `http://127.0.0.1:8082/api/`，直接进入 `/aiDoc/generateOutline`，未经过激活页；
  - 桌面快捷方式目标：`C:\Windows\System32\wscript.exe`，参数：`"C:\Program Files\SmartInvest\launcher.vbs"`。
- 最新安装包：`installer/output/SmartInvestSetup.exe`，160.5MB。

## 2026-11-29 P29 个人包体积清理

- 发现：`target/classes/static` 多次增量构建残留旧前端 hash 文件，jar 内 `static/js` 有 87 个文件，而当前 `dist` 只有 42 个。
- 处理：改为 `mvn clean package` 后重新打包，前端静态资源不再重复进入 jar；`trim-jar.ps1` 继续只保留 Windows x86_64 SQLite native。
- 结果：
  - jar：152.75MB → 145.82MB；
  - 安装包：163.0MB → 160.5MB；
  - 前端 JS：87 个 → 43 个。
- 个人包仍包含完整 Spring Boot fat jar（依赖约 114MB）、前端静态资源（约 40MB）和 JRE 运行时（约 44MB），所以不会接近源码压缩包大小。
- 最新安装包：`installer/output/SmartInvestSetup.exe`，160.5MB。

## 2026-11-29 P28 修复 Windows 启动器重复启动

- 问题：双击桌面图标时，`launcher.ps1` 无条件再次执行 `start-services.bat`，并先显示启动进度窗口；即使后端已经运行，也会出现“启动完成，正在进入”。
- 修复：
  - 启动器先请求 `/api/app/info`，已就绪直接打开系统并退出，不显示进度窗口；
  - 端口 8082 已监听但尚未就绪时，只等待现有进程，不重复启动 Java；
  - 只有端口未监听时才启动服务并显示进度；
  - `start-services.bat` 增加 8082 端口保护，避免重复拉起后端 Java。
- 验证：后端已运行时执行安装目录 `launcher.ps1`，约 475ms 直接退出并打开系统；Java 进程数启动前后均为 1。
- 最新安装包：`installer/output/SmartInvestSetup.exe`，163.0MB。

## 2026-11-29 P27 修正模型设置 Tab 位置

- 问题：Element Plus 当前版本 DOM 中 Tabs 内容在 Header 之前，`ModelSettings` 使用纵向 flex 后 Header 被挤到页面左下角。
- 修复：给 `.el-tabs__header` 设置 `order:-1`，内容区保持 `order:0; flex:1`。
- 结果：Tab 固定在内容区顶部左侧，当前验证 Header `top=76px`、Content `top=107px`。
- 最新安装包：`installer/output/SmartInvestSetup.exe`，163.0MB。

## 2026-11-29 P26 模型设置文案调整

- “模型设置”第一个 Tab 由“对话模型”改为“通用模型”，更符合该配置同时服务智能问答、标书智写等全部智能体请求的定位。
- 第二个 Tab 保持“Embedding 模型”；配置字段、启用逻辑和本地索引链路不变。
- 最新安装包：`installer/output/SmartInvestSetup.exe`，163.0MB。

## 2026-11-29 P25 知识库强制 Embedding + 本地向量索引

- 上传规则：
  - 个人版未启用 Embedding 时，前端“上传文件/上传文件夹”置灰，知识库提示条说明原因；
  - 后端 `/knowledge/upload` 同步强校验，未启用 Embedding 直接拒绝，避免保存无法检索的“死文件”；
  - 只有已完成本地索引的文件才允许在“文章生成 → 选择知识库”中出现。
- 本地索引链路：
  - 新增 `KbLocalIndexService`，文件文本切分（800 字/100 字重叠）后调用当前启用配置的 OpenAI 兼容 `/embeddings`；
  - 向量写入 `%LOCALAPPDATA%\XingeSingle\data\knowledge-index.db`，按 `node_id/model/dim` 存储，不经过 Dify/Milvus；
  - PDF 使用 PDFBox，docx 使用 POI XWPF，doc 使用 POI HWPF，txt/md 直接读取；不依赖外部解析服务；
  - 检索时对选中文件做本地余弦相似度排序，返回 `content/score/nodeId/fileId/fileName`，结构保持原 `KbRetrieveResp`，前端无需改流程。
- 状态与恢复：
  - 新增状态 `4=未索引`；启动后按本地实际分段数校准旧文件，没有分段的旧文件不再伪装成“已完成”；
  - 新增“重建索引”按钮和 `POST /knowledge/reindex`，可对已有本地文件重新建立索引；
  - 索引失败显示失败原因，原文件仍可预览；未完成索引的文件不可用于文章生成。
- 生成选择：
  - 知识库树只加载 `indexStatus=2` 的文件；
  - “按知识库生成”未勾选任何节点时给出提示，不再静默按“直接生成”处理。
- 验证：
  - 临时本地 Embedding 服务验证通过：txt 生成 1 个分段，PDF 生成 14 个分段；本地检索返回正确文件与相似度评分；
  - 验证后已删除临时 Embedding 配置、测试文件和测试索引，当前真实数据只有 1 个旧 PDF，状态为“未索引”；
  - 用户配置真实 Embedding 后，在知识库点击“重建索引”即可恢复可用。
- 最新安装包：`installer/output/SmartInvestSetup.exe`，162.9MB。

## 2026-11-29 P24 模型设置双 Tab + Embedding 配置

- 页面：
  - 新增 `ModelSettings.vue`，把“对话模型 / Embedding 模型”放在同一个“模型设置”菜单下；
  - `/personal/modelConfig` 改为双 Tab 页面，支持 `?tab=embedding` 直接打开 Embedding；
  - Embedding 配置列表、新增、编辑、启用/停用、测试连接、删除完成；
  - 配置字段保持通用最小集：名称、Base URL、API Key、模型名、向量维度（可选）。
- 后端：
  - 新增 `embedding_model_config` 表（V5），字段与通用 OpenAI `/embeddings` 协议对应；
  - 新增实体/Mapper/Service/Controller：`/agent/embedding-model-config/**`；
  - API Key 沿用 AES 加密、列表脱敏；同一时间只允许一个启用配置；
  - 测试连接调用 `POST {baseUrl}/embeddings`，校验 `data[0].embedding`。
- 知识库页面：未启用 Embedding 时显示提示条“文件可保存/预览，但无法建立语义索引”，并可跳转 `模型设置?tab=embedding`。
- 当前还没有接“本地切分 + 本地向量索引”的索引流水线；当前知识库仍是本地文件存储/预览，Embedding 只完成了配置与连接能力，下一步再接本地索引库。
- 验证：双 Tab 页面已打开；Embedding 列表接口为空；创建/列表脱敏/删除接口已验证；V5 迁移已在真实库执行。
- 最新安装包：`installer/output/SmartInvestSetup.exe`，162.5MB。

## 2026-11-29 P23 未配置模型禁止进入大纲生成

- 问题：关键信息提取页点“下一步”会直接进入大纲生成，模型配置为空时到生成阶段才报错。
- 修复：`stepExtract.vue` 的 `nextStep` 先调用 `/agent/model-config/list`，检查是否存在 `enabled=true` 的模型。
  - 没有启用模型：不切步骤，弹出“未配置模型”，可直接点“去配置模型”跳转 `/personal/modelConfig`；
  - 配置检查接口异常：阻止进入并提示稍后重试；
  - 有启用模型：才继续进入大纲生成。
- 当前模型配置为空，符合“每次安装由用户自行配置”的规则。
- 最新安装包：`installer/output/SmartInvestSetup.exe`，162.5MB。

## 2026-11-29 P22 模板原文件预览 / 知识库本地文件状态修复

- 模板预览真正原因：本地 PDF 接口本身 200，但 Spring Security 返回 `X-Frame-Options: DENY`，浏览器拒绝在 iframe 中显示原始文件。
  - `SecurityConfig` 改为 `.headers().frameOptions().sameOrigin()`；
  - 实测 `/api/minio/...pdf?inline=true` 返回 `X-Frame-Options: SAMEORIGIN`、`Content-Type: application/pdf`；
  - 模板 detail 的 `previewUrl` 在前端已转为相对 `/api/...`，不再固定 8082。
- 知识库“排队中/失败”真正原因：个人版上传文件虽已保存到本地，但仍异步调用 Dify 创建索引；无 Dify 时连接超时，状态失败。
  - `KbNodeServiceImpl` 在 `app.mode=personal` 下不再调用 Dify；
  - 新上传文件直接标记 `COMPLETED`；
  - 历史 WAITING/PARSING/FAILED 文件在个人版首次列目录时统一恢复为 COMPLETED，并清理 Dify 关联字段/错误信息；
  - 文件实体仍在 `%LOCALAPPDATA%\XingeSingle\files`，不依赖 MinIO。
- 验证：
  - 当前知识库文件状态由失败变为“已完成”，`errorMsg=null`；
  - 模板 PDF 预览响应头 `X-Frame-Options: SAMEORIGIN`；
  - 当前授权仍为 3 天激活，模型配置为空。
- 最新安装包：`installer/output/SmartInvestSetup.exe`，`162.3MB`，SHA256 `7A5B9AE8BAEEE6EB02CF7932F20F5804139C6C175079DD1DB0314852554FB77C`。

## 2026-11-29 P21 试用期必须先输入激活码

- 规则：个人版 `TRIAL` 试用状态也不能进入系统，必须先提交有效激活码；只有 `ACTIVATED`（有效授权）和 `DISABLED`（开发模式）放行。
- 前端：
  - `Activate.vue` 的 `canEnter` 移除 `TRIAL`，试用页不再显示“进入系统”；
  - `router/guard.ts` 对非 `ACTIVATED/DISABLED` 状态统一跳激活页，阻止直接输入业务 URL。
- 后端：
  - `LicenseGuardInterceptor` 只放行 `ACTIVATED/DISABLED`；`TRIAL/EXPIRED/INVALID` 返回 403 `4031`。
  - 已用独立临时授权目录验证：新装为 `TRIAL`，带登录 token 调用 `/write/doc/pageQuery` 返回 403；`/app/license/status` 正常。
- 当前机器已有正确的 3 天激活码，`exp=1796158683`（到期 `2026-12-02 04:58`），可直接进入。
- 安装包已重建：`installer/output/SmartInvestSetup.exe`，162.3MB。

## 2026-11-29 P20 激活码再次显示永久修复

- 再次解码当前 `license.json`，载荷仍为 `exp:0`，说明这次提交的激活码本身是永久码；不是激活页把 3 天显示成永久。
- 签发脚本默认值有坑：`sign.ps1` 和 `sign-license.bat` 在天数留空时默认 `0`（永久），与用户“输入 3 天”的预期不一致。
- 修复：
  - `sign.ps1` 天数留空默认改为 `3`，仍可显式输入 `0` 表示永久；
  - `sign-license.bat` 天数留空默认改为 `3`；
  - 保留 `-` 空客户名/参数防左移逻辑。
- 已重新为当前机器签发并激活正确的 3 天授权：`exp=1796158683`，到期 `2026-12-02 04:58:03`。
- 以后签发时应确认脚本输出 `Customer=... Days=3`，或直接解码激活码载荷确认 `exp` 非 0。

## 2026-11-29 P19 模板预览 / 上传页比例 / 模型配置清空

- 模板预览：`review.vue` 不再直接使用后端返回的 `http://127.0.0.1:8082/...`，本地地址统一转换成当前站点的 `/api/...` 相对地址；避免安装版端口变化或服务重启时 iframe 显示“127.0.0.1 拒绝连接”。模板原始 PDF 请求已确认返回 200。
- 上传页左右比例：`step1.vue` 的 `.hero-left/.hero-right` 统一 `flex: 1 1 50%; width: 50%; box-sizing: border-box`；安装版实测两栏各 562px（此前左栏因 padding 偏宽）。
- 模型配置：新增 `V4__clear_llm_model_config.sql`，升级时清空 `llm_model_config`；种子库保持 `version=4` 且该表为空，用户自行在“模型配置”中新增。当前安装库已执行 V4，接口返回配置数 0。
- 知识库：确认现有设计包含“根目录 / 新建文件夹 / 上传文件夹”，仅根目录支持新建和上传文件夹，文件夹内不再创建子文件夹；不是误显示。
- 第五张“签发激活码”图：它是厂商侧的快捷脚本入口（`wangdao/tools/签...bat` → `sign.ps1`），不是安装包内封装的激活信息。安装包只包含公钥；激活码必须由厂商用私钥针对客户机器码签发。已修正该快捷批处理为 CRLF 换行。
- 重新打包：`installer/output/SmartInvestSetup.exe`，**162.3MB**；安装版验证模板、比例、模型空配置和 3 天授权状态正常。

## 2026-11-29 P18 激活码“输入3天却显示永久”修复

- 解码用户当前 `license.json` 中的激活码载荷，实际为 `exp:0`，即签名时确实把 0 天/永久写进了授权码，不是前端显示错误。
- 根因：`sign.ps1` 通过 PowerShell 5 调用 Java 时，空客户名参数会被丢弃，导致后面的 `3` 左移成 customer，days 落到默认值 0，最终签成永久；`sign-license.bat` 也存在客户名缺省时参数左移风险。
- 修复：
  - `LicenseGenerator` 支持 `-` 表示空客户名；
  - `sign.ps1` 空客户名传 `-`，并校验天数必须是数字；
  - `sign-license.bat` 支持 `<machineCode> <days>` 简写，空客户名转成 `-`；同时修正该批处理文件的 CRLF 换行；
  - 已用 `machineCode + 3天` 实测：生成的 payload 为 `exp=1796157051`，不是 0。
- 已为当前机器重新签发并激活 3 天授权，激活页显示到期时间 `2026-12-02 04:26`，顶部不再显示“永久”。
- 原有永久授权文件保留：`%LOCALAPPDATA%\XingeSingle\license\license.json.activated-backup-20261129`。

## 2026-11-29 P17 上传解析失败 / 个人版登录提示 / 首屏授权页修复

- 上传解析失败根因：上传组件使用原生 `axiosWithHeaders`，没有携带个人版 `/api` 前缀，实际请求 `8082/v1/files/upload`，后端真实地址是 `/api/v1/files/upload`，所以文件卡直接显示“解析失败”。
  - 修复 `utils/header.ts`：统一为原生 axios 补 `VUE_APP_APIHOST`（`/api`），同时避免重复前缀。
  - 已在安装版用真实上传验证：请求为 `POST /api/v1/files/upload`，返回 200，文件状态 success。
- 个人版“登录失效，请重新登录”根因：旧 token 失效后，请求拦截器仍按企业版逻辑弹通知并跳登录页；个人版本应自动恢复，不应出现登录概念。
  - `utils/request.ts`：个人版 401 自动清理旧 token、刷新并走自动登录，不弹“登录失效”；企业版逻辑不变。
  - 已用无效旧 token 验证：自动恢复，无刷新循环、无登录失效通知。
- 首屏授权页根因：个人版守卫只拦截 EXPIRED/INVALID，TRIAL 状态直接进入业务页，未展示机器码/激活码/试用页。
  - `router/guard.ts`：个人版首次进入先到 `/activate`，用户点“进入系统”后记录当前窗口已确认，后续不再打断。
  - `Activate.vue`：点“进入系统”或激活成功后写入确认标记，再进入业务页。
- 本机授权验证：旧永久激活文件已备份为 `%LOCALAPPDATA%\XingeSingle\license\license.json.activated-backup-20261129`，当前恢复为 3 天试用，激活页正常显示机器码、激活码输入、3 天试用和“进入系统”。
- 新增包：`installer/output/SmartInvestSetup.exe`，161.4MB；已覆盖安装验证，旧 MySQL/MinIO 目录保持清理状态。
- 测试上传产生的 `upload-prefix-test.txt` 文件记录和本地文件已删除。

## 2026-11-29 P16 安装版“异常”通知死循环修复

- 现象：安装版登录页/业务页不间断弹出“异常”，实际接口不断请求 `http://127.0.0.1:8082/viewLog` 并返回 404。
- 根因：
  - `.env.personal` 没有配置 `VUE_APP_APIHOST=/api`，安装版 axios baseURL 为空；
  - 全局错误上报使用绝对路径 `/viewLog`，在 `/api/` 部署下被解析到根路径；
  - 上报失败返回被拒绝的 Promise，`window.onunhandledrejection` 又再次上报，形成 404 → 异常 → 再上报死循环。
- 修复：
  - `.env.personal` 增加 `VUE_APP_APIHOST=/api`；
  - `api/com.ts` 错误上报改为相对路径 `viewLog`，并吞掉上报失败；
  - `utils/request.ts` 对 `viewLog` 请求失败静默，避免再次弹通知；错误消息取值增加空值保护。
- 重新构建：
  - personal 前端、static、后端 jar、裁剪 jar、嵌套 SQLite jar、Inno Setup 全部重建；
  - 新安装包：`installer/output/SmartInvestSetup.exe`，**161.4MB**；
  - 已在安装版实际验证：登录页/招标文件页无连续异常，`/viewLog` 404 循环消失；
  - 上传页仍为当天第二个排版（`TENDER DOSSIER` / 信鸽专递），未回退。
- 安装验证：新安装包已覆盖安装，`C:\Program Files\SmartInvest` 只剩 `app/config/db/redis/runtime`，旧 `mysql/minio` 目录已被清理；无 mysqld/minio 进程。

## 2026-11-29 P15 个人版交付清理与重新出包

- 目标：个人版压缩包只保留运行必需内容，清理旧 MySQL/MinIO、历史安装包和编译残留。
- 已删除：
  - `installer/output-new` ~ `output-new17` 全部历史安装包；
  - 重复的 `installer/output` 旧包、构建日志、`_mysql-sql-backup`；
  - `%LOCALAPPDATA%\XingeSingle\mysql`（224.1MB 旧 MySQL 数据）和 `...\minio`（2.3MB 旧对象存储数据）；
  - 旧安装 MinIO 进程已停止。
- 说明：`C:\Program Files\SmartInvest` 下的旧 MySQL/MinIO 二进制需要管理员权限，当前会话无法删除；新安装包在检测到已有 SQLite 库时会自动清理这两个旧目录。
- 重新构建：
  - 前端 personal 模式重新构建，static 40.0MB 已复制并裁剪；
  - 后端 jar 重新构建并裁剪 SQLite native（保留 Windows x64）；
  - `StoreNestedJar` 修正嵌套 SQLite jar 为 STORED，避免 Spring Boot loader 报 compressed nested jar；
  - `pkg/db/app.db` 为 v3 种子库；
  - 新安装包：`installer/output/SmartInvestSetup.exe`，**161.1MB**；
  - 当前 `pkg`：**193.0MB**（app jar 146.4、JRE 44.2、Redis 1.8、SQLite 0.5）。
- 安装器补充：`installer.iss` 在升级且检测到已有 `%LOCALAPPDATA%\XingeSingle\data\app.db` 时，删除旧 `{app}\mysql`、`{app}\minio`；没有 SQLite 库时仍保留 MySQL 目录用于一次性迁移。
- 验证：新 `pkg/app/smartinvest.jar` 可正常启动，SQLite schema `version=3`，后端接口正常。

## 2026-11-29 P14 SQLite 与 MySQL 表结构对齐 + user_version 迁移落地

- 目标：验证 SQLite 与旧 MySQL 的表、字段、类型、可空性、主键、自增、索引、默认值一致；不引入 Flyway 额外表。
- 对齐结果：
  - 旧 MySQL `aimodel_doc` 与 SQLite：**54 张表名完全一致**；
  - 字段：MySQL 717 / SQLite 717，字段顺序也一致；修正了唯一的差异 `llm_model_config.enabled_guard`；
  - 主键、自增（47 张）、非主键索引（26 张有索引表）完全一致；
  - 可空性 0 差异；默认值仅 MySQL `bit b'0'` 与 SQLite `0` 的表示差异，语义一致；
  - 旧库 54 张表行数与迁移日志逐表一致，真实本地库迁移后行数不变。
- 修复：
  - 新增 `V2__fix_llm_model_config_enabled_guard.sql`：补 `enabled_guard` 虚拟生成列，移除原来的部分唯一索引，改为与 MySQL 相同的 `enabled_guard` 唯一索引。
  - 新增 `V3__align_llm_model_config_column_order.sql`：重建该小表，把 `enabled_guard` 放回 MySQL 相同列顺序。
  - 新增 `SqliteSchemaMigrationRunner`：启动时读取 `PRAGMA user_version`，按 `db/sqlite/V*__*.sql` 顺序执行；旧库 `user_version=0` 自动基线为 1；迁移前用 `VACUUM INTO` 备份；迁移失败阻止应用启动。
  - 不使用 Flyway，不新增任何迁移历史表。
  - 种子库 `installer/pkg/db/app.db` 已修正并 checkpoint 成单文件，`user_version=3`；旧真实库已自动升级到 3，备份为 `app.db.bak-20261129-025501` 和 `app.db.bak-20261129-030305`。
  - 同步修正一次性迁移工具 `SqliteMigrationTest`：重新生成数据库时创建 `enabled_guard` 生成列和唯一索引，不再生成部分唯一索引，避免以后重新出种子库时又把差异带回来。
  - 新增 `SqliteSchemaMigrationRunnerTest`：验证 legacy baseline → V2 → V3、备份、生成列、列顺序和“最多一条启用配置”的唯一约束。
- 验证：
  - 新装种子库启动：`database schema is up to date: version=3`；
  - 旧库启动：`legacy database detected` → 备份 → `V2` → `V3` → `version=3`，迁移日志在 `Started ApplicationMain` 之前；
  - 迁移前后 54 张业务表行数一致（`sys_login_log` 因验证登录新增 3 条，不是迁移改动）；
  - `/api/write/doc/pageQuery`、`/api/agent/model-config/list` 正常；
  - 生成列行为测试：允许多条 enabled=0，只允许一条 enabled=1。
- 涉及：`wangdao/src/main/resources/db/sqlite/V2__fix_llm_model_config_enabled_guard.sql`、`SqliteSchemaMigrationRunner.java`、`pkg/db/app.db`。
- 注意：当前 `pkg/app/smartinvest.jar` 仍是旧 jar，正式安装包需在最终源码后重建。

## 2026-11-29 P13 激活页两个按钮对齐

- 现象：激活页“激活”和“进入系统”两个 100% 宽按钮左右边缘不一致。
- 根因：Element Plus 默认给相邻 `.el-button` 增加 `margin-left`，第二个 100% 宽按钮因此整体右移/溢出。
- 修复：`Activate.vue` 的 `.submit` 改为块级 flex 并显式 `margin: ... 0`，同时复位 `.submit + .submit` 的左右外边距、补 `box-sizing: border-box`。
- 验证：两个按钮 `getBoundingClientRect` 均为 `left=460 / right=980 / width=520`，上下边缘对齐。
- 涉及：`zhitouAssistant/src/views/license/Activate.vue`。

## 2026-11-29 P12 顶部返回箭头“退不出去”修复

- 现象：编辑器里点左上角反向箭头没有真正离开 AI 写作；URL 变成 `generateOutline` 后又被向导恢复到 `step3`，视觉上仍停在编辑器。
- 根因：
  - `aiDocTopNav.goBack` 在 `docEditor` 分支只 `push('/aiDoc/generateOutline')`，没有清草稿；向导 `restoreWizard` 读回上次 `activeStep=step3`，重新渲染编辑器。
  - 退出时同步等待 IndexedDB 清理；个别情况下清理迟迟不返回，`router.push` 永远不执行。
- 修复：
  - 箭头统一走“确认退出 → 清草稿 → 安全返回”，不再从编辑器跳回会恢复 `step3` 的向导页。
  - 恢复旧版 `exitTo` 的安全返回：上一页仍是 AI 写作页/登录页或无历史时，回退到 `/aiDoc/myFiles`。
  - 草稿清理最多等 600ms，超时先退出，清理后台继续，避免被 IndexedDB 卡死。
  - 顶部“招标文件”入口从 AI 写作页点击时同样清理本次草稿；路由 `afterEach` 对 `docEditor → myFiles` 也补上清理。
- 验证：编辑器点箭头 → 确认 → 进入“招标文件”列表；再次进入“标书智写”是干净 `step1`，无旧文件/旧解析。测试产生的空文档 846 已删除。
- 涉及：`zhitouAssistant/src/views/layout/components/aiDocTopNav.vue`、`zhitouAssistant/src/router/guard.ts`。
- 注意：前端 dev server 已重启；正式安装包仍未重建。

## 2026-11-29 P11 招标文件“字符数”统计口径统一

- 现象：同一个招标文件在列表中出现 607、3503、2005、38086、41757 等多种字符数，甚至有 `words > content.length`。
- 根因：`write_doc.words` 历史值来源混用——部分行按成稿 `content` 统计，部分行按招标文件 `bid_content` 统计；且旧接口返回的是“中文按字、英文按词”的字数，不是列名所示的字符数。
- 修复：
  - `WriteDocServiceImpl.words()` 改为离线字符统计：去 HTML 标签/实体后统计非空白字符（中文、英文、数字、标点都算）。
  - `pageQuery` 返回列表时统一按 `bid_content` 重算；没有招标文件正文才回退 `content`；返回前清空正文，避免列表响应变大。
  - `saveContent` 保存时也优先按 `bid_content` 统计，和列表口径一致；模板新建按字符数统计。
- 验证：当前 8 条记录中，同一招标文件分别统一为 38086 / 41757；未解析成功的空记录为 0。接口 `POST /api/write/doc/pageQuery` 已复核。
- 涉及：`wangdao/src/main/java/com/grgbanking/wangdao/service/write/impl/WriteDocServiceImpl.java`。
- 注意：当前验证用 `target/smartinvest-0.1-SNAPSHOT.jar` 重启后端；正式安装包仍需最终源码重建。

## 2026-11-28 P10 前端“仅个人版”构建

- 根因：`router/modules/system.ts`、`wangdao.ts`、`whiteList.ts` 使用 `import('@/views/' + file)` 动态路径，webpack 会生成全量 views 上下文，把企业页面/图片一起打包。
- 改动：
  - `whiteList.ts` 改为静态 `import()`；
  - 新增 `system.personal.ts`（空路由）、`wangdao.personal.ts`（仅根跳转+登录，静态 import）；
  - `vue.config.js` 在 `VUE_APP_EDITION=personal` 时用 `NormalModuleReplacementPlugin` 替换 `system`/`wangdao` 模块；
  - 新增 `.env.personal`（必须含 `NODE_ENV=production`，否则 `--mode personal` 会退化为非压缩构建）。
- 构建命令：`npx vue-cli-service build --mode personal`。
- 结果：dist **65MB → 50.2MB**（js 11.7→9.6，img 32.6→24.4），产物中企业路由标识为 0。
- 注意：默认构建（不带 `--mode personal`）行为不变；个人包打包时需使用 personal 模式并复制到 `wangdao/src/main/resources/static`。
- 后续待做：移除 AWS SDK（~20MB）、Milvus SDK+gRPC（~13MB）、Swagger UI（~5MB），以及 TinyMCE/图片压缩。

## 2026-11-28 P9 MinIO 改本地磁盘存储

- 目标：去掉 MinIO 二进制（108MB）与外部服务依赖，文件直接存本机。
- 新增 `base/storage/LocalFileStorage`：按“桶 + key”存到本地目录，保留 `/api/minio/**` 预览地址，前端与控制器无需改。
- `SysFileInfoServiceImpl`：内部 `AmazonS3` 调用全部替换为 `LocalFileStorage`；`getEndpoint()` 返回本地访问前缀；建桶=建目录，桶策略为空实现。
- 配置：`cloud.aws.s3.localPath`（`FILE_STORAGE_DIR`），默认 `%LOCALAPPDATA%/XingeSingle/files`；`start-services.bat`/`start.bat` 不再启动 MinIO，注入 `FILE_STORAGE_DIR=%DATA%\files`。
- 同时修正：生产代码里 5 个类误用 assertj/junit，已改用 Guava/Hutool；`spring-boot-starter-test` 改为 `scope=test`，`milvus-sdk-java` 排除 testcontainers。运行 jar 248.2MB。
- 打包：`installer.iss` 移除 minio 目录，`pkg/minio` 已删除，`pkg` 462.3MB。
- 验证：不启动 MinIO，新 jar 9.5s 启动；本地读写 `/api/minio/wangdao-web/*.txt` 返回 200。
- 未打包安装包（按用户要求，等后续逻辑完成后再最终打包）。

## 2026-11-28 P8 安装包瘦身（419.8MB → 329.2MB）

- MySQL：551MB → 125.7MB。删除 `lib/mecab`（日文分词词典 130MB）、`mysqlclient.lib` 等开发库、`mysqlrouter/mysqlpump/mysqlbinlog` 等运维工具、`*debug*.dll`、`include/docs`；保留 `mysqld/mysql/mysqladmin` + 运行必需 DLL + `share/plugin/private`。验证：全新初始化 + 导入 01-schema 成功建 54 表。
- JRE：完整 JDK 218MB → jlink 运行时 76.2MB（`java.se` + 必要 jdk 模块）。验证：jar 启动成功（9.8s，无缺模块）。
- jar：281MB → 253.2MB。`spring-boot-starter-test` 加 `scope=test`；`milvus-sdk-java` 排除 `testcontainers:milvus`/`junit-jupiter`。验证：运行 jar 无 testcontainers/assertj/mockito/junit 且正常启动。
- 安装包：419.8MB → 329.2MB。
- 产物：`installer/output-new12/SmartInvestSetup.exe`（329.2MB，16:01:20）。
- 注意：`installer/pkg` 为打包源（570MB），`output-*` 为历史包，可按需清理。

## 2026-11-28 P7 信鸽问答/生成本章 404 根因修复

- 现象：信鸽问答把 Tomcat 404 HTML 当回答显示；“生成本章/全文”一直生成中或失败。
- 根因：SSE 走原生 `fetch`（sseService/chatMessages），但地址写成带前导斜杠的 `/v1/chat-messages`，绕过 axios baseURL，实际请求 `http://host/v1/chat-messages`（缺少上下文 `/api`），命中 Tomcat 404。
- 修复：统一改为 `/api/v1/chat-messages`，涉及 `aiDoc/docEditor/index.vue`（3 处）、`docEditor/components/giChatPanel.vue`、`docEditor/components/paragraph.vue`。
- 说明：`agent/api.ts`、`step1.vue` 的 `/v1/...` 走 axios，会自动拼接 baseURL，保持不变。
- 产物：`installer/output-new11/SmartInvestSetup.exe`（419.8MB，15:45:27）。

## 2026-11-28 P6 首次启动被校对种子阻断修复

- 现象：新装后后端一直起不来（3307 通，但 6380/9100/8082 全关）。
- 根因：`installer/pkg/sql/04-proofread.sql` 为 GBK 编码，`mysql < file` 按 utf8mb4 读取导致 `ERROR 1406 Data too long for column 'name'`，`init-db.bat` 的 `if errorlevel 1 exit /b 1` 使脚本退出，后续 Redis/MinIO/Java 未启动。
- 修复：校对种子改写为 UTF-8（不含 BOM）；`04-proofread` 导入失败改为告警继续，不再阻断启动；当前库已重新导入 5 条校对项（CHAR_LENGTH=3/4/4/4/4 校验通过）。
- 产物：`installer/output-new10/SmartInvestSetup.exe`（419.7MB，15:14:30）。

## 2026-11-28 P5 启动修复 / 体积与性能分析 / 个人版 UI 调整

**目标**：解决重装后后端起不来、激活文案不合理、启动慢，以及个人版多余入口与关键信息提取页布局。

**关键修复**
- `installer/pkg/start-services.bat`、`init-db.bat`：编辑后变成 LF 换行导致 cmd 解析错乱、后端根本不启动；统一改回 CRLF 且批处理内不含中文，重建并验证。
- `init-db.bat`：后台 mysqld 独占同一日志文件导致 `ALTER USER`/建库静默失败（root 空密码、`aimodel_doc` 未创建）；改为初始化与 mysqld 分文件写日志，设密码改用独立 SQL 文件，并增加“用密码登录校验”。
- 启动优化：新增 `milvus.enabled` 开关（默认 true，个人包设 false），跳过不存在的 Milvus 连接与集合初始化；`application.yml` 关闭 mapper DEBUG；Druid `initialSize/minIdle` 5/10→2/2；启动参数加 `-XX:TieredStopAtLevel=1`。实测启动 23.6s→9.75s。
- 授权文案：`LicenseService.evaluateTrial` 在 `trialDays<=0` 时返回“软件未激活，请输入激活码”，不再显示“试用已到期”。

**个人版 UI**
- `aiDocHeader.vue`：个人版隐藏右上角用户/管理员区（激活后免登录，无需展示）。
- `aiDocSidebar.vue`：个人版在左侧主导航新增“设置 → 模型配置”（路由 `/personal/modelConfig`）。
- `stepExtract.vue`：关键信息提取双栏高度放大（`min-height: calc(100vh - 240px)`），「下一步」按钮从页底移到右侧“招标关键信息”标题行右上角。

**产物**
- `installer/output-new5/SmartInvestSetup.exe`（419.5MB）

**备注**
- 模型配置存于数据库 `llm_model_config`，重装清库会一并删除，需重新配置；未配置模型时生成会等待大模型，属预期。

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
## 2026-11-28 数据库统一迁移：MySQL → SQLite（个人版交付）

### 目标与范围
- 个人版不再依赖 MySQL/中间件：首次启动从内置 SQLite 种子库初始化，升级保留本地数据。
- 后端 SQL 已按 SQLite 改写；MySQL 仅用于“旧版升级迁移”的读取源，不再作为运行时数据库。

### 结构/种子库
- 以 `01-schema.sql/02-data.sql/03-user.sql/04-proofread.sql` 在干净库 `aimodel_seed` 初始化，再用 JDBC 元数据迁移到 SQLite，**54 张表逐表行数校验一致**。
- 生成 `installer/pkg/db/app.db`（约 528KB，单文件，已 WAL checkpoint）。
- `bigint/int/tinyint`→INTEGER，`decimal`→NUMERIC，`datetime`→TEXT，`text/json`→TEXT，`blob`→BLOB；`AUTO_INCREMENT`→`INTEGER PRIMARY KEY AUTOINCREMENT`。
- MySQL 生成列 `enabled_guard` 改为 SQLite 部分唯一索引 `... WHERE enabled=1`；无外键。
- datetime 默认值改为 `(datetime('now','localtime'))`，避免 SQLite UTC 与历史本地时间相差 8 小时。
- 注意：MySQL 8 的 `DEFAULT_GENERATED` 也会让 JDBC 报 `IS_GENERATEDCOLUMN=YES`，迁移工具已按 `information_schema.EXTRA` 只识别真正的 `VIRTUAL/STORED GENERATED`，否则会漏掉 `create_time/update_time`。

### 运行时
- 新增 `application-sqlite.yml`：SQLite 数据源、HikariCP、排除 Druid 自动配置、WAL/busy_timeout、`mybatis-plus.db-type=SQLITE`。
- `MybatisPlusConfig` 分页方言改为按 `mybatis-plus.db-type` 取值（MYSQL/SQLITE）。
- 新增 `SqliteLocalDateTimeTypeHandler`，兼容 TEXT 日期；通过 `type-handlers-package` 注册。
- 默认 profile 为 `dev,sqlite`；启动脚本显式 `--spring.profiles.active=dev,sqlite`。注意 sqlite 必须在 dev/prod 之后，否则会被 MySQL 配置覆盖。
- `start-services.bat`：首启只拷贝种子库；已有 `%LOCALAPPDATA%\XingeSingle\data\app.db` 绝不覆盖。

### SQL 兼容
- `CONCAT(...)` → `a || b`；`GROUP_CONCAT(... SEPARATOR ',')` → `GROUP_CONCAT(...)`（默认逗号）；去掉聚合内 `ORDER BY`。
- `FIND_IN_SET(x, REPLACE(col,' ',','))` → `instr(',' || replace(col,' ',',') || ',', ',' || x || ',') > 0`。
- 直连 SQLite 验证：用户 modelAuth 聚合、句子/模板分类聚合、LIKE 拼接、路径前缀、知识库自连接均通过。

### 自测结果
- 54 表建表/行数一致；默认 profile `dev,sqlite`；自动登录 200；个人信息 personal。
- 文档/模板/句子/校对/文章/素材/分类树接口 200；校对项新增→修改→删除全链路通过（`create_time/update_time`、关键字、自增 id 正确）。
- `/v1/files/upload` 上传 → 本地磁盘落盘 → `sys_file_info` → 带 token 预览 200 → 删除同时清理磁盘文件。
- 模板新增（`subClassificationId=null`）→ 详情（templateContent 正确）→ 更新内容 → 删除；模板预览 200。
- 二次启动不覆盖已有库：写入校对项后重启仍在（count 6 → 重启仍 6）。
- 旧开发库迁移：`write_doc=5`、`write_template=1`、`write_proofread=5`、`sys_file_info=17`、`sys_login_log=9` 等全部带入；校对历史缺失的 create_time/update_time 由新默认值补齐。
- 模拟旧版升级：保留旧 MySQL 数据、删除 data/app.db，`start-services.bat` 自动启动旧 mysqld → `--migrate-db` → 成功替换为 SQLite（5 文档/1 模板/5 校对可见）。

### 安装/升级/包体
- 删除包内 MySQL（125.7MB），新增 SQLite 种子；安装包 `installer/output-new16/SmartInvestSetup.exe` **235.7MB**（旧包 258.8MB）。
- 安装脚本保留 `{app}\mysql` 供首次升级迁移；本地 `%LOCALAPPDATA%\XingeSingle`（data/files/license/logs/mysql）原地保留。
- `start-services.bat` 首启逻辑：已有 SQLite 库 → 直接使用；无库但有旧 MySQL 数据 → 自动迁移（迁移到临时文件，成功才替换，失败回退种子）；都没有 → 拷贝种子。
- `reset-data.bat` 仍是唯一清空本地数据入口；README 已改为 SQLite 说明。

### 范围与已知
- 源码已切为 SQLite 运行时；MySQL 数据源/mapper 语法不再兼容，不能再把 `dev/prod` 单独当 MySQL 用。
- 企业版后端与本版共用同一套 SQLite 代码，SQL/CRUD 自测覆盖了主要查询；但企业版前端与安装包本轮未重新构建/回归，需单独出包验证。
- 旧 MinIO 对象目录 `%LOCALAPPDATA%\XingeSingle\minio` 未自动转成本地文件；当前模板预览已确认在 `files` 中可读，若旧数据存在仅存于 MinIO 的对象，需额外迁移。
- 旧 MySQL 服务和 `%LOCALAPPDATA%\XingeSingle\mysql` 保留不删；迁移成功后应用不再使用。

### 验证入口
- 种子迁移测试：`mvn -q -Dtest=SqliteMigrationTest test`（`MYSQL_DB=aimodel_seed`）。
- 结构检查：`mvn -q -Dtest=SqliteInspectTest test`。
- SQL 兼容：`mvn -q -Dtest=SqliteSqlTest test`。
- 旧库升级：`mvn -q -Dtest=DbMigrateTest test`；或 `java -jar pkg/app/smartinvest.jar --migrate-db --mysql-db=aimodel_doc --seed=pkg/db/app.db --out=...`。

## 2026-11-29 标书智写：应用内模块切换保留草稿、步骤和上传文件

### 现象
- 上传招标文件/解析/抽取过程中，去“模型配置”等模块再返回，标书智写回到第一步，文件丢失，必须重新上传。
- 用户只是做一次旁路设置，却被系统当成“退出并放弃当前标书”。

### 根因
- `router/guard.ts` 的 `afterEach`：离开 `generateOutline` 到任何非 `docEditor` 页面都调用 `clearBidDraftOnExit()`，删除 IndexedDB 草稿/文件/wizard 和 sessionStorage。
- `outline/index.vue` 的 `restoreWizard`：应用内二次进入且 URL 没有 `?step=` 时，主动 `clearWizardState()` 并回到 `step1`。
- `router/guard.ts` 的全局 `beforeEach` 无条件 `stopAllAgentTasks()`，切换模块会停止进行中的智能体任务。

### 修改
- `router/guard.ts`
  - 移除 `afterEach` 中的 `clearBidDraftOnExit()`。
  - `stopAllAgentTasks()` 仅在 `/login`、`/logout` 时执行；模型配置、模板库、我的文档等内部模块切换不再停止任务。
- `outline/index.vue`
  - 移除 `wizardEnteredInSession` 的“二次进入清空”分支。
  - `restoreWizard` 始终按 `query.step` → wizard 快照 → 第一步恢复；step1 自身通过 `restoreDraft` 从 IndexedDB 恢复文件。
- 保留 `clearAllBidDraft` 供退出登录/显式清理使用；不再由普通路由切换触发。

### 自测
- 在“关键信息抽取”步骤切到“招标文件”再返回：仍停在关键信息抽取，5 个页签和内容在。
- 在第一步上传 `draft-preserve-test.txt`，切到“招标文件”再返回：文件仍在文件列表，不需要重新上传。
- 测试文件已从本地草稿清理，未保留在用户数据中。
- 说明：当前默认“继续上次工作”；“新建标书/放弃草稿”的显式入口尚未新增，后续可补。

## 2026-11-29 标书智写：响应依据分值与“上一步”按钮修复

### 0 分问题
- 现象：响应依据全部 0 分，偶尔有分。
- 根因：
  - `stepOutline.vue` 调本地 Agent 时只传 `text_input`（招标全文），没有把“评分标准”tab 的 `extractView.score` 传进去，模型无法知道分值。
  - 前端 `applyOutlineResult` 只认 `item.分值`，字段缺失或返回 `score/分数/35分` 时被 `?? 0` 静默变成 0。
- 修改：
  - 前端 `runOutline` 增加 `extract_input`、`score_input`（来自 `extractView` 和 `score` tab）。
  - `agent/prompts/outline.txt` 增加评分标准输入区，并明确：分值必须从评分标准原样复制，禁止模型自造；找不到填 null；资格审查/符合性/通用补章才填 0；总分要一致。
  - 前端评分解析兼容 `分值/分数/score/points/"35分"`；缺失时按评分因素名称从评分标准兜底；全部技术评分项仍未识别时提示检查评分标准。
  - 资格审查/符合性审查是“通过制”，不参与评分：卡片不再显示误导性的 `0分`，改为显示“资格项”；技术/服务/商务评分项才显示分数。

### 返回按钮
- `stepExtract` 增加“上一步”（回到文件上传/解析）。
- `stepOutline` 增加“上一步”（回到关键信息抽取）。
- `outline/index.vue` 的 `toStep` 同步 URL `?step=`，点“上一步”后刷新不会又跳回上一步。

### 自测
- 步骤三“大纲生成”页面加载正常，默认示例显示 10 分，“上一步”按钮可见。
- 点“上一步”从大纲生成回到关键信息抽取；再点“上一步”回到上传页，URL 同步为无 `step`。
- 后端使用源码 `agent/prompts` 重启，`PromptStore` 已加载新 `outline.txt`。
- 说明：当前安装包里的旧 jar 仍是旧 prompt；正式出包时需要重新构建后端 jar 并复制到 `pkg/app`。

### 2026-11-29 评分口径修正 + 编辑器返回
- 产品确认：响应依据“分值”以智能体返回值为唯一来源。已删除前端按“评分标准”兜底/回填的逻辑，只保留字段名（分值/分数/score/points）和“35分”这类数字格式兼容；智能体返回 0 就显示 0，缺失显示“未评分”。
- 资格审查/符合性审查本身是“通过制”，智能体返回 0 属于正常；不再修改其显示值。
- `docEditor/index.vue` 左侧目录栏增加“‹ 返回”按钮：向导第四步返回“大纲生成”，独立打开编辑器返回“招标文件”列表。
- 自测：从第四步编辑器点击返回，正确回到大纲生成；页面/按钮正常渲染。

### 2026-11-29 按反馈恢复旧返回箭头，撤销临时返回/评分兜底
- 恢复 `aiDocTopNav` 顶部反向箭头（逻辑取自原 `aiDocHeader`）：标书智写/编辑器点击后确认“退出后将丢失当前AI写作进度”，清空当前草稿并返回“招标文件”列表；重新进入从第一步/上传页开始，不再带旧文件、旧解析、旧大纲。
- 撤销此前加在 `stepExtract`、`stepOutline`、编辑器目录栏的临时“上一步/返回”按钮，避免多个返回入口。
- 点顶部“招标文件”退出 AI 写作时也会清空草稿；去“模型设置”等内部配置页仍保留当前草稿（保留之前“改设置不丢进度”的修复）。
- 评分按要求只显示智能体返回值：已移除前端按评分标准兜底/回填；只保留 `分值/分数/score/points/"35分"` 的读取兼容。资格审查/符合性审查返回 0 属于正常。
- 自测：
  - 大纲页点击顶部箭头 → 确认 → 回招标文件，IndexedDB `meta/wizard` 与 session 清空。
  - 重新进入标书智写 → 第一步上传页干净，无旧文件。
  - 第四步编辑器正常渲染，顶部箭头可见并同样清空退出。
  - 测试生成的空文档 844/845、测试上传文件记录已清理。
