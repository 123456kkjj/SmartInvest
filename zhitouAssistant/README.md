# wangDaoModel 智投助手

## 分支说明

| 分支名称 | 说明 | 执行指令 | 部署环境 |
| -------- | ---- | ---- | ---- |
| main   | 生产环境 | -- | -- |
| develop      | 开发环境 | -- | -- |
| --      | -- | -- | -- |
| rel-normal-、release-normal-      | 构建基础版本 | npm run build | 39.20，COP生产 |
| rel-arm-、release-arm-      | 构建基础版本（ARM） | npm run build | 花都 |
| rel-oa-、release-oa-      | 构建OA免登陆版本 | npm run build:oa | -- |
| rel-coplogin-、release-coplogin-      | 构建法务风控COP免登陆版本 | npm run build:coplogin | COP法务风控 |
| rel-noBrand-、release-noBrand-      | 构建无品牌标识版本 | npm run build:noBrand | 农商行 |
| rel-grcbank-、release-grcbank-      | 构建基础版本（农商行） | npm run build:grcbank | 农商行番禺 |

## 运行环境说明

| 环境 | 说明 | 备注 |
| :-- | :-- | :-- |
| serve | 开发环境 | -- |
| serve:law | 开发环境（法务风控） | -- |
| serve:coplogin | 开发环境（法务风控：COP免登录版） | -- |
| serve:oa | 开发环境（oa） | -- |
| serve:huadu | 开发环境（花都） | 目前花都用了完整功能（分支：rel-arm-），该指令停用 |
| serve:noBrand | 开发环境（无品牌标识版本，使用在：荔湾） | -- |
| serve:grcbank | 开发环境（农商行版本，使用在：农商行番禺） | -- |
| -- | -- | -- |
| build | 生产环境 | -- |
| build:law | 生产环境（法务风控） | -- |
| build:coplogin | 生产环境（法务风控：COP免登录版） | -- |
| build:oa | 生产环境（oa） | -- |
| build:huadu | 生产环境（花都）  | 目前花都用了完整功能（分支：rel-arm-），该指令停用 |
| build:noBrand | 生产环境（无品牌标识版本，使用在：荔湾） | -- |
| build:grcbank | 生产环境（农商行版本，使用在：农商行番禺） | -- |

## 全局配置文件

``` menu
├─ src
│  ├─ api
│  ├─ assets 静态资源
│  │  ├─ css 
│  │  │  ├─ global.scss 全局样式
│  │  │  ├─ layout.scss 布局样式
│  │  │  ├─ mixin.scss 
│  │  │  ├─ valriables.scss 样式变量定义
│  ├─ components
│  ├─ config
│  ├─ router
│  ├─ store
│  ├─ utils 工具
│  ├─ views
```

## 运行环境

1. 安装依赖

``` shell
npm ci
```

> 请使用 `npm ci` 安装依赖：它会严格按照 `package-lock.json` 安装锁定版本，保证所有人、所有环境的依赖完全一致。
> 注意：`npm ci` 会删除现有 `node_modules` 后重新安装；只有在修改了 `package.json` 依赖时才使用 `npm install`（它会同时更新 `package-lock.json`，改完记得提交 lockfile）。

2. 启动开发环境

``` shell
npm run serve
```

3. 启动开发环境（法务风控）

``` shell
npm run serve:law
```

Tip: 如果simple-mind-map安装错误请试用以下命令
```

npm install simple-mind-map --registry https://registry.npmmirror.com
```
