/*
 * @Author: baitianxin 495017135@qq.com
 * @Date: 2025-07-07 15:49:28
 * @LastEditors: baitianxin 495017135@qq.com
 * @LastEditTime: 2025-07-28 10:19:29
 * @FilePath: \zhitouAssistant\vue.config.js
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
const { defineConfig } = require("@vue/cli-service");
const path = require("path");
const webpack = require("webpack");

// 个人版构建（--mode personal）：把企业路由模块替换为空桩，避免企业页面/图片被打包
const isPersonalEdition = process.env.VUE_APP_EDITION === "personal";

module.exports = defineConfig({
  transpileDependencies: true,
  publicPath: process.env.NODE_ENV === "production" ? "./" : "/",
  outputDir: "dist",
  productionSourceMap: false,
  configureWebpack: {
    resolve: {
      alias: {
        "vue3-pdf": path.resolve(__dirname, "src/utils/vue3-pdf-patch.ts"),
      },
    },
  },
  chainWebpack: (config) => {
    if (isPersonalEdition) {
      config.plugin("personal-router-stubs").use(webpack.NormalModuleReplacementPlugin, [
        /modules[\\/](system|wangdao)$/,
        (resource) => {
          resource.request = resource.request.replace(/(system|wangdao)$/, "$1.personal");
        },
      ]);
    }
  },
  devServer: {
    port: 8010,
    // open: true,
    hot: true,
    compress: false,
    // https: true, // 启用HTTPS
    // 配置反向代理
    proxy: {
     "/api": {
        target: 'http://127.0.0.1:8082/', //本地后端
        // target: 'http://10.1.62.60:8082/', //泽帆环境
        // target: 'http://10.62.11.7:8082/', //目前测试环境

        // target: 'http://10.62.25.2:30202/', //测试环境
        // target: 'http://10.62.25.2:30102/', //测试环境
        // target: 'http://10.1.51.19:80/', // 立文
        //target: 'https://testwonderchat.grgbanking.com:30201/', //测试环境
        // target:'http://10.252.39.20:30200/',
        // target: 'https://aicore.grgbanking.com:30200/',
        // target: 'http://10.1.53.30:80', //冉尧ip
        // target: 'http://10.1.87.131:80', // 子童
        // target: 'http://10.1.52.27:80', //纪恒ip
        //target: 'http://10.1.52.25:80', //何胜ip
        //  target: 'http://10.53.4.54:30200',
        //target: "http://10.62.25.2:32320/", //测试环境
        // target: "http://10.1.136.80:80/", //测试环境
        // target: "http://10.1.53.25:80/", //国兴ip
        ws: true,
        changeOrigin: true,
        logLevel: 'debug',
        rewrite: path =>path.replace(RegExp(`^/api`),'/api'),
        bypass(req,res,options){
          const proxyUrl = new URL(options.rewrite(req.url),(options.target))
          res.setHeader("x-res-proxyUrl",proxyUrl);
        }
      },
      // 智能体网关: 后端 wangdao(8082) 内置的 Dify 协议兼容层(替代原 Dify 平台)
      // 后端 context-path 为 /api, 网关接口实际路径为 /api/v1/**
      '/v1':{
        target: 'http://127.0.0.1:8082',
        ws: true,
        changeOrigin: true,
        logLevel: 'debug',
        pathRewrite: { '^/v1': '/api/v1' },
      },
      // MinerU 文档解析(本地 docker: D:\DevRoot\Tools\ai-stack)
      '/mineru':{
        target: 'http://127.0.0.1:8000',
        changeOrigin: true,
        logLevel: 'debug',
        pathRewrite: { '^/mineru': '' },
      },
      // OnlyOffice Document Server（OOXML 编辑器），地址待部署后填入，也可用 VUE_APP_ONLYOFFICE_SERVER 直连
      '/onlyoffice':{
        target: process.env.ONLYOFFICE_SERVER_URL || 'http://10.62.32.69:8080',
        changeOrigin: true,
        logLevel: 'debug',
        pathRewrite: { '^/onlyoffice': '' },
      },
    },
    client: {
      overlay: false,
    },
  },
});
