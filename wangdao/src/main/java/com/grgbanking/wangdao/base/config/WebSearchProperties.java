package com.grgbanking.wangdao.base.config;

import cn.hutool.core.date.StopWatch;
import cn.hutool.core.lang.Assert;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpStatus;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.grgbanking.wangdao.utils.HttpUtils;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@Getter
public class WebSearchProperties {

    @Value("${web-search.type}")
    private String type;

    @Value("${web-search.api-url}")
    private String apiUrl;

    @Value("${web-search.api-key}")
    private String apiKey;

    @Value("${web-search.param-freshness}")
    private String paramFreshness;

    @Value("${web-search.param-summary}")
    private String paramSummary;

    @Value("${web-search.param-count}")
    private Integer paramCount;

    public JSONArray webSearch(String query) {

        String uuid = UUID.randomUUID().toString();

        JSONObject webRequest = new JSONObject();
        webRequest.put("query", query);
        webRequest.put("freshness", paramFreshness);
        webRequest.put("summary", paramSummary);
        webRequest.put("count", paramCount);

        JSONArray webContent = new JSONArray();

        log.info("[网页搜索] 请求 {} ===> {} \n{}", uuid, apiUrl, webRequest);
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        HttpResponse response = null;
        try {
            response = HttpUtil.createPost(apiUrl)
                    .body(webRequest.toString())
                    .bearerAuth(apiKey)
                    .timeout(300000)
                    .execute();
        } catch (Exception e) {
            log.error("[网页搜索] 请求 {} ===> {}, 失败\n{}", uuid, apiUrl, webRequest, e);
            Assert.isTrue(Boolean.FALSE, "算法接口请求失败");
        }

        int responseStatus = response.getStatus();
        String responseBody = response.body();

        stopWatch.stop();
        log.info("[网页搜索] 响应 {} <=== {} [{} - {}s]\n{}", uuid, apiUrl, responseStatus, stopWatch.getTotalTimeSeconds(), responseBody);
        Assert.isTrue(HttpStatus.HTTP_OK == responseStatus, "算法接口响应失败");

        Assert.notBlank(responseBody, "算法接口响应内容错误");

        try {
            JSONObject resp = JSON.parseObject(responseBody);
            JSONObject data = resp.getJSONObject("data");
            JSONObject webPages = data.getJSONObject("webPages");
            JSONArray values = webPages.getJSONArray("value");

            for (int i = 0; i < values.size(); i++) {
                JSONObject value = values.getJSONObject(i);

                JSONObject content = new JSONObject();
                content.put("siteName", value.getString("siteName"));
                content.put("datePublished", value.getString("datePublished"));
                content.put("name", value.getString("name"));
                content.put("summary", value.getString("summary"));
                content.put("url", value.getString("url"));

                webContent.add(content);
            }
        } catch (Exception e) {
            log.error("[网页搜索] 内容解析失败: {}", responseBody, e);
        }

        return webContent;
    }
}
