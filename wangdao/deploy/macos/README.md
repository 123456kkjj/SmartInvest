# SmartInvest macOS 版构建说明

> 与 Windows 版功能一致：内嵌 JRE、MySQL、Redis、MinIO、前后端，离线激活码绑定机器码。
> **必须在 macOS 机器上构建和验证**（中间件是平台二进制，Windows 无法交叉编译）。

## 一、准备 macOS 版组件

在 macOS 上准备并放入 `payload/`：

| 目录/文件 | 来源 |
|---|---|
| `payload/runtime/` | macOS 版 JDK 17（`jlink` 或完整 JDK，路径 `runtime/bin/java`） |
| `payload/mysql/` | MySQL 8.0 macOS 版（`mysql/bin/mysqld`、`mysql/bin/mysql` 等） |
| `payload/redis/` | Redis macOS 版（`redis/redis-server`、`redis/redis.conf`） |
| `payload/minio/` | MinIO macOS 版（`minio/minio`，官方 darwin 二进制） |
| `payload/app/smartinvest.jar` | 本项目 `mvn -DskipTests package` 产物 |
| `payload/sql/` | `00-init.sql`、`01-schema.sql`、`02-data.sql`、`03-user.sql` |
| `payload/init-db.sh`、`start-services.sh`、`stop.sh`、`SmartInvest.command` | 本目录脚本 |

> 注意：macOS 版 MySQL 的 `mysqld` 可能需要 `lib`/`share` 同目录；Redis 配置里 `requirepass 123456`。

## 二、构建 .pkg

```bash
cd wangdao/deploy/macos
bash build-pkg.sh
# 产物：SmartInvest.pkg
```

## 三、安装与启动

1. 双击 `SmartInvest.pkg` 安装到 `/Applications/SmartInvest`；
2. 双击 `SmartInvest.command`（或打包成 `.app`）启动；
3. 首次启动自动初始化内嵌 MySQL（30~60 秒）；
4. 打开 `http://127.0.0.1:8082/api/` → 激活页 → 输入激活码。

## 四、机器码

`MachineCodeService` 已支持 macOS：
- `machineGuid`：`ioreg` 的 `IOPlatformUUID`（唯一）
- `baseboard`：`system_profiler` 的整机序列号
- `cpu`：`Chip` / `Processor Name`
- `disk`：`diskutil info /` 的 `Volume UUID`
- `mac`：Java 原生

## 五、可选：打包成 .app（无终端窗口）

用 Platypus 把 `SmartInvest.command` 包成 `.app`（脚本类型，隐藏窗口），或：

```bash
osacompile -o SmartInvest.app -e 'do shell script "cd /Applications/SmartInvest && ./start-services.sh > /dev/null 2>&1 &"'
```

## 六、已知限制

- 需要 macOS 构建环境（无法在 Windows 上出 pkg/dmg）；
- 代码签名/公证（Apple Notarization）需开发者账号，否则首次打开需右键「打开」；
- 中间件需 macOS 版二进制，体积与 Windows 版相近。
