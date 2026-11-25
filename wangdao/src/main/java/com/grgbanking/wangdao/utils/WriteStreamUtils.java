package com.grgbanking.wangdao.utils;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.grgbanking.wangdao.domain.param.write.ai.WriteStreamData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.codec.ServerSentEvent;
import reactor.core.publisher.Flux;

import java.util.Objects;
import java.util.UUID;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2025-06-05 16:37
 */
@Slf4j
public class WriteStreamUtils {

    // 辅助方法：验证数据有效性
    public static boolean isValidData(String data) {
        if (Objects.isNull(data)) return false;

        try {
            return JSON.parseObject(data) != null;
        } catch (Exception e) {
            return false;
        }
    }

    // 辅助方法：解析数据并创建事件
    public static ServerSentEvent<String> parseAndCreateEvent(String data, String writeId, StringBuffer answer) {
        JSONObject delta = new JSONObject();

        try {
            JSONObject jsonObject = JSON.parseObject(data);
            if (jsonObject != null) {
                JSONArray choices = jsonObject.getJSONArray("choices");
                if (choices != null && !choices.isEmpty()) {
                    delta = choices.getJSONObject(0).getJSONObject("delta");
                }
            }
        } catch (Exception e) {
            log.error("[写作流式] writeId={}, data={} 转换json失败", writeId, data);
        }

        String content = delta.getString("content");
        if (StrUtil.isNotBlank(content)) {
            answer.append(content);
        }

        return createEvent("message", delta.toString(), writeId);
    }

    public static ServerSentEvent<String> createStartEvent(WriteStreamData eventData, String writeId) {
        return createEvent("start", JSON.toJSONString(eventData), writeId);
    }

    public static ServerSentEvent<String> createEndEvent(WriteStreamData eventData, String writeId) {
        return createEvent("end", JSON.toJSONString(eventData), writeId);
    }

    public static ServerSentEvent<String> createErrorEvent(Throwable e,WriteStreamData eventData, String writeId) {
        eventData.setMsg(e.getMessage());
        return createEvent("error", JSON.toJSONString(eventData), writeId);
    }


    // 辅助方法：创建开始事件
    public static Flux<ServerSentEvent<String>> startEvent(WriteStreamData eventData, String writeId) {
        return Flux.just(createEvent("start", JSON.toJSONString(eventData), writeId));
    }

    // 辅助方法：创建结束事件
    public static Flux<ServerSentEvent<String>> endEvent(WriteStreamData eventData, String writeId) {
        return Flux.just(createEvent("end", JSON.toJSONString(eventData), writeId));
    }

    // 辅助方法：错误处理
    public static Flux<ServerSentEvent<String>> errorEvent(Throwable e, WriteStreamData eventData, String writeId) {
        log.error("[写作流式] writeId={} 处理异常", writeId, e);
        eventData.setMsg(e.getMessage());
        return Flux.just(
                createEvent("error", JSON.toJSONString(eventData), writeId)
        );
    }

    public static ServerSentEvent<String> createEvent(String event, String data, String requestId) {
        if (Objects.isNull(data)) {
            data = "";
        }
        return ServerSentEvent.builder(data)
                .event(event)
                .id(UUID.randomUUID().toString())
                .comment(requestId)
                .build();
    }

}
