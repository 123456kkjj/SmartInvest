# SmartInvest macOS 版构建与安装说明

> 与 Windows 版功能一致：内嵌 JRE 17、MySQL 8.0、Redis、MinIO、前后端，离线激活码绑定机器码。
> **安装包内已包含全部组件，客户安装后无需联网下载任何东西。**

## 一、构建方式

### 方式 A：GitHub Actions（推荐，无需本地 Mac 环境）

推送 `feature/macos` 分支即可触发 `.github/workflows/macos-build.yml`，产物在 Actions 的 `SmartInvest-macOS` artifact 中（`SmartInvest.pkg`）。

> 仓库需要在构建期间为 **public**（免费 macOS runner）；构建完成后可改回 private。
> 运行配置 `MINERU_TOKEN` 通过仓库变量 `vars.MINERU_TOKEN` 注入安装包，源码仓库不保存。

### 方式 B：本地 Mac

```bash
# 1. 准备 payload（runtime/mysql/redis/minio/app/sql/脚本）
#    可参考 .github/workflows/macos-build.yml 的 "Prepare payload" 步骤
# 2. 生成 pkg
cd wangdao/deploy/macos
bash build-pkg.sh
# 产物：SmartInvest.pkg
```

`payload/` 目录内容：

| 目录/文件 | 来源 |
|---|---|
| `payload/runtime/` | macOS 版 JDK 17（`runtime/bin/java`） |
| `payload/mysql/` | MySQL 8.0 macOS 自包含 tar.gz |
| `payload/redis/` | Redis 源码编译的 `redis-server`（`make MALLOC=libc BUILD_TLS=no`） |
| `payload/minio/` | MinIO 官方 darwin 二进制 |
| `payload/app/smartinvest.jar` | 本项目 `mvn -DskipTests package` 产物 |
| `payload/sql/` | `00-init.sql`、`01-schema.sql`、`02-data.sql`、`03-user.sql` |
| `payload/config.env` | 运行配置（如 `MINERU_TOKEN`），由构建时注入，不入库 |

## 二、安装与使用（客户侧）

1. **双击 `SmartInvest.pkg`** 安装；
   - 未做 Apple 公证，首次若提示「无法验证开发者」，**右键 → 打开** 即可（只需一次）。
2. 安装完成，打开 **启动台 / 应用程序** 里的 **SmartInvest**；
   - Apple 芯片（M1/M2/M3）Mac 首次可能提示安装 **Rosetta**，点「安装」即可（系统组件，一次性）。
3. 首次启动会自动初始化内嵌 MySQL（约 30~90 秒），随后自动打开浏览器进入激活页；
4. 输入激活码激活后即可使用（激活码绑定本机机器码）。

## 三、数据与日志位置

| 内容 | 路径 |
|---|---|
| 数据库 / MinIO / 授权 | `~/Library/Application Support/SmartInvest/` |
| 日志 | `~/Library/Application Support/SmartInvest/logs/` |
| 程序 | `/Applications/SmartInvest`（`/Applications/SmartInvest.app` 为启动器） |

## 四、卸载

打开 `/Applications/SmartInvest/卸载 SmartInvest.command`，按提示确认即可（会同时删除本地数据）。

## 五、机器码

`MachineCodeService` 已支持 macOS：
- `machineGuid`：`ioreg` 的 `IOPlatformUUID`
- `baseboard`：`system_profiler` 的整机序列号
- `cpu`：`Chip` / `Processor Name`
- `disk`：`diskutil info /` 的 `Volume UUID`
- `mac`：Java 原生

## 六、已知限制

- **未做代码签名/公证**：安装 pkg 时需右键「打开」一次；正式对外建议购买 Apple Developer 账号（$99/年）做签名+公证。
- **x86_64 构建**：当前用 Intel runner 构建，Apple 芯片 Mac 通过 Rosetta 运行；如需原生 arm64 包，改用 `macos-14` runner 并替换为 arm64 版中间件。
- 中间件端口：MySQL 3307、Redis 6380、MinIO 9100/9101、后端 8082。
