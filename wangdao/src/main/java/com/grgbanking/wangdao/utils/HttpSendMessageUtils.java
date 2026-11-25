package com.grgbanking.wangdao.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

/**
 * @Description: 消息发送工具
 */
public class HttpSendMessageUtils {
    public static void sendMessageHttpStart(HttpServletResponse response, Map<String, Object> params ) throws IOException {
        JSONObject start = new JSONObject();
        start.put("code", 1);
        start.put("params", params);
        // 0状态码代表回答内容开始
        HttpEventStream.stream(response, JSON.toJSONString(start, SerializerFeature.WriteMapNullValue));
    }

    public static void sendMessageHttpEnd(HttpServletResponse response, Map<String, Object> params) throws IOException {
        JSONObject end = new JSONObject();
        end.put("code", 0);
        end.put("params", params);
        // 1状态码代表回答内容结束
        HttpEventStream.stream(response, JSON.toJSONString(end, SerializerFeature.WriteMapNullValue));
    }

    public static void sendMessageHttpError(HttpServletResponse response, String message) throws IOException {
        // 500状态码代表回答异常
        JSONObject content = new JSONObject();
        content.put("code", 500);
        content.put("message", message);
        content.put("response", message);
        HttpEventStream.stream(response, JSON.toJSONString(content, SerializerFeature.WriteMapNullValue));
    }

    public static void sendMessageHttp(Object content, HttpServletResponse response) throws IOException {
        HttpEventStream.stream(response, content);
    }

    public static void sendMessageHttpStandardFormat(String content, HttpServletResponse response) throws IOException {
        HttpEventStream.stream(response, StandardFormat.answerBuild(content));
    }

    public static void sendMessageHttpBlocking(String jsonString, HttpServletResponse response) throws IOException {
        HttpEventStream.blocking(response, jsonString);
    }

    public static void sendMessageHttpStream(String event, String jsonString, HttpServletResponse response) throws IOException {
        HttpEventStream.stream(response, jsonString, event);
    }
}
