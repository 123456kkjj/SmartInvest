package com.grgbanking.wangdao.utils;

import cn.hutool.core.date.StopWatch;
import cn.hutool.core.lang.Assert;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpStatus;
import cn.hutool.http.HttpUtil;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import lombok.extern.slf4j.Slf4j;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2025-03-25 14:03
 */
@Slf4j
public class HttpUtils {

    /**
     * 获取最后[SEP]符号内是数据
     * @param responseBody
     * @return
     */
    private static String lastResponseBody(String responseBody) {
        if (StringUtils.isNotEmpty(responseBody) && responseBody.contains("[SEP]")) {
            String[] bodys = responseBody.split("\\[SEP\\]");
            responseBody = bodys[bodys.length - 1];
        }
        return responseBody;
    }

    public static String sendPost(String uuid, String url, String requestBody) {

        log.info("[{}]请求 ===> {} \n{}", uuid, url, requestBody);
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        HttpResponse response = null;
        try {
            response = HttpUtil.createPost(url).body(requestBody).timeout(300000).execute();
        } catch (Exception e) {
            log.error("[{}]请求 ===> {}, 失败\n{}", uuid, url, requestBody, e);
            Assert.isTrue(Boolean.FALSE, "算法接口请求失败");
        }

        int responseStatus = response.getStatus();
        String responseBody = response.body();

        stopWatch.stop();
        log.info("[{}]响应 <=== {} [{} - {}s]\n{}", uuid, url, responseStatus, stopWatch.getTotalTimeSeconds(), responseBody);
        Assert.isTrue(HttpStatus.HTTP_OK == responseStatus, "算法接口响应失败");

        Assert.notBlank(responseBody, "算法接口响应内容错误");

        // 去除[SEP]符号
        responseBody = lastResponseBody(responseBody);

        return responseBody;
    }
}
