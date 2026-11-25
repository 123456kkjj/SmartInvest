/*
 * @(#) TextCheckAPIDemo.java 2016年2月3日
 *
 * Copyright 2010 NetEase.com, Inc. All rights reserved.
 */
package com.grgbanking.wangdao.service.chat.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grgbanking.wangdao.base.config.NeteaseTextCheckConfig;
import com.grgbanking.wangdao.domain.param.textcheck.NeteaseTextCheckResponse;
import com.grgbanking.wangdao.service.chat.INeteaseTextCheckService;
import com.grgbanking.wangdao.utils.HttpClient4Utils;
import com.grgbanking.wangdao.utils.SignatureUtils;
import com.grgbanking.wangdao.utils.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.Consts;
import org.apache.http.HttpStatus;
import org.apache.http.client.HttpClient;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * 调用易盾反垃圾云服务文本V5在线检测接口
 *
 * @author yidun
 * @version 2021年08月31日
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NeteaseTextCheckServiceImpl implements INeteaseTextCheckService {

    private final NeteaseTextCheckConfig neteaseTextCheckConfig;

    @Override
    public boolean isEnabled() {
        return neteaseTextCheckConfig.isEnabled();
    }

    /**
     * 在线文本检测
     *
     * @param content
     * @param type
     * @return
     */
    @Override
    public NeteaseTextCheckResponse textCheck(String content, String type) {
        // 构造返回结果
        NeteaseTextCheckResponse textCheck = new NeteaseTextCheckResponse();
        JSONObject result = new JSONObject();
        Map<String, String> params = new HashMap<String, String>();
        // 1.设置公共参数
        params.put("secretId", neteaseTextCheckConfig.getSecretId());
        params.put("businessId", neteaseTextCheckConfig.getBusinessId());
        params.put("version", "v5");
        params.put("timestamp", String.valueOf(System.currentTimeMillis()));
        params.put("nonce", String.valueOf(new Random().nextInt()));
        // MD5, SM3, SHA1, SHA256
        params.put("signatureMethod", "MD5");

        // 2.设置私有参数
        params.put("dataId", UUID.randomUUID().toString());
        params.put("content", content);
        // params.put("dataType", "1");
        // 输入检测
        params.put("type", type);
        // params.put("ip", "123.115.77.137");
        // params.put("account", "java@163.com");
        // params.put("deviceType", "4");
        // params.put("deviceId", "92B1E5AA-4C3D-4565-A8C2-86E297055088");
        // params.put("callback", "ebfcad1c-dba1-490c-b4de-e784c2691768");
        // params.put("publishTime", String.valueOf(System.currentTimeMillis()));
        // 主动回调地址url,如果设置了则走主动回调逻辑
        // params.put("callbackUrl", "http://***");

        // 预处理参数
        params = Utils.pretreatmentParams(params);
        // 3.生成签名信息
        String signature = SignatureUtils.genSignature(neteaseTextCheckConfig.getSecretKey(), params);
        params.put("signature", signature);

        try {
            // 4.发送HTTP请求，这里使用的是HttpClient工具包，产品可自行选择自己熟悉的工具包发送请求
            String response = HttpClient4Utils.sendPost(httpClient, neteaseTextCheckConfig.getApiUrl(), params, Consts.UTF_8);

            // 5.解析接口返回值
            JsonObject jObject = new JsonParser().parse(response).getAsJsonObject();
            int code = jObject.get("code").getAsInt();
            String msg = jObject.get("msg").getAsString();

            boolean httpStatus = (HttpStatus.SC_OK == code);
            if (!httpStatus) {
                result.put("message", String.format("ERROR: code=%s, msg=%s", code, msg));
                log.info("易盾反垃圾云服务文本在线检测接口访问异常 {}", JSON.toJSONString(result));
                textCheck.setMessage(JSON.toJSONString(result));
            } else {
                if (jObject.has("result")) {
                    JsonObject resultObject = jObject.getAsJsonObject("result");
                    // 内容安全结果
                    if (resultObject.has("antispam")) {
                        JsonObject antispam = resultObject.getAsJsonObject("antispam");
                        if (antispam != null) {
                            String taskId = antispam.get("taskId").getAsString();
                            String dataId = antispam.get("dataId").getAsString();
                            int suggestion = antispam.get("suggestion").getAsInt();
                            int resultType = antispam.get("resultType").getAsInt();
                            int censorType = antispam.get("censorType").getAsInt();
                            boolean isRelatedHit = antispam.get("isRelatedHit").getAsBoolean();
                            JsonArray labels = antispam.get("labels").getAsJsonArray();
                            result.put("suggestion", suggestion);
                            result.put("message", String.format("INFO: code=%s, msg=%s", code, msg));
                            log.info("【内容安全结果】结果响应 {}", JSON.toJSONString(result));
                            textCheck.setSuggestion(suggestion);
                            textCheck.setMessage(JSON.toJSONString(result));
                        }
                    }
                } else {
                    result.put("message", String.format("ERROR: code=%s, msg=%s", code, msg));
                    log.info("【内容安全结果】异常响应 {}", JSON.toJSONString(result));
                    textCheck.setMessage(JSON.toJSONString(result));
                }
            }
        } catch (Exception e) {
            result.put("message", String.format("ERROR: msg=%s", e.getMessage()));
            log.info("易盾反垃圾云服务文本在线检测接口发送HTTP请求异常 {}", JSON.toJSONString(result));
            textCheck.setMessage(JSON.toJSONString(result));
        }
        return textCheck;
    }

    /**
     * 实例化HttpClient，发送http请求使用，可根据需要自行调参
     */
    private static HttpClient httpClient = HttpClient4Utils.createHttpClient(100, 20, 2000, 2000, 2000);

}
