package com.grgbanking.wangdao.server.sse;

import com.alibaba.fastjson2.JSONObject;
import com.grgbanking.wangdao.utils.DateTimeUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * @author hsheng
 * @description: SseServer业务封装类
 * @date 2023/8/31 9:26
 */
@Slf4j
public final class SseServer {

    //private SseServer() {}

    /**
     * clientId的SseEmitter对象映射集
     */
    private static Map<String, SseEmitterWrap> sseEmitterMap = new ConcurrentHashMap<>();

    private static ExecutorService executorService = Executors.newFixedThreadPool(5);

    /**
     * 创建sse连接
     * @param clientId - 客户端id（唯一）
     * @return
     */
    public static SseEmitter createConnect(String clientId) {
        if (!StringUtils.hasLength(clientId)) {
            throw new RuntimeException("clientId不能为空");
        }
        /*SseEmitterWrap sseEmitterWrap = sseEmitterMap.get(clientId);
        if (Objects.nonNull(sseEmitterWrap)) {
            SseEmitter sseEmitter = sseEmitterWrap.getSseEmitter();
            //sseEmitterMap.remove(clientId);
            sseEmitter.complete();
            removeClientId(clientId);
        }*/

        removeClientId(clientId);
        // 设置连接超时时间。0表示不过期，默认是30秒，超过时间未完成会抛出异常
        SseEmitter sseEmitter = new SseEmitter(0L);

        // 注册回调
        // complete()方法会触发此回调，completionCallBack方法中又调用complete()方法，会导致触发2次回调 所以注释此方法
        // sseEmitter.onCompletion(completionCallBack(clientId));
        sseEmitter.onTimeout(timeOutCallBack(clientId));
        sseEmitter.onError(errorCallBack(clientId));

        SseEmitterWrap sseEmitterWrap = new SseEmitterWrap(sseEmitter);
        sseEmitterMap.put(clientId, sseEmitterWrap);
        log.info("创建sse连接成功，当前连接总数={}，clientId={}", sseEmitterMap.size(), clientId);
        if (!clientId.contains("pc")) { // pc端不发送消息
            executorService.execute(() -> {
                try {
                    Thread.sleep(1000);
                    //sseEmitter.send(SseEmitter.event().reconnectTime(1000L).data("连接成功"));  // 发送连接成功的提示信息
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("code", 200);
                    sseEmitterMap.get(clientId).getSseEmitter().send(SseEmitter.event().data(jsonObject.toJSONString()));  // 发送连接成功的提示信息
                } catch (Exception e) {
                    log.error("sse发送连接信息异常", e);
                }
            });
            /*try {
                //sseEmitter.send(SseEmitter.event().reconnectTime(1000L).data("连接成功"));  // 发送连接成功的提示信息
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("code", 200);
                sseEmitterMap.get(clientId).getSseEmitter().send(SseEmitter.event()
                        .data(jsonObject.toJSONString()));  // 发送连接成功的提示信息
                log.info("sse发送连接信息成功");
            } catch (Exception e) {
                log.error("sse发送连接信息异常", e);
            }*/
        }
        sseEmitterWrap.refreshConnectTime();
        return sseEmitterWrap.getSseEmitter();
    }

    /**
     * 给指定clientId发消息
     * @param clientId - 客户端id（唯一）
     * @param message   - 消息文本
     */
    public static void sendMessage(String clientId, String message) {
        if (sseEmitterMap.containsKey(clientId)) {
            SseEmitterWrap sseEmitterWrap = sseEmitterMap.get(clientId);
            try {
                sseEmitterWrap.getSseEmitter().send(message, MediaType.APPLICATION_JSON);
                sseEmitterWrap.refreshConnectTime();
            } catch (IOException e) {
                log.error("sse发送消息异常，clientId={}", clientId, e);
                //sseEmitter.complete();
            }
        } else {
            //log.error("连接不存在或者超时，clientId={}", clientId);
            //throw new RuntimeException("连接不存在或者超时，clientId=" + clientId);
        }
    }

    /**
     * 给所有clientId广播发送消息
     * @param message
     */
    public static void broadcastSendMessage(String message) {
        sseEmitterMap.forEach((clientId, sseEmitterWrap) -> {
            try {
                sseEmitterWrap.getSseEmitter().send(message, MediaType.APPLICATION_JSON);
                sseEmitterWrap.refreshConnectTime();
            } catch (IOException e) {
                log.error("sse广播发送消息异常，clientId={}", clientId, e);
                removeClientId(clientId);
            }
        });
    }

    /**
     * 给指定clientId集合群发消息
     * @param clientIds
     * @param message
     */
    public static void broadcastSendMessage(List<String> clientIds, String message) {
        if (CollectionUtils.isEmpty(clientIds)) {
            return;
        }
        // 去重
        clientIds = clientIds.stream().distinct().collect(Collectors.toList());
        clientIds.forEach(clientId -> sendMessage(clientId, message));
    }

    /**
     * 给指定组群发消息（即组播，让clientId满足组命名确定即可）
     * @param groupId
     * @param message
     */
    public static void groupSendMessage(String groupId, String message) {
        if (CollectionUtils.isEmpty(sseEmitterMap)) {
            return;
        }
        sseEmitterMap.forEach((clientId, sseEmitterWrap) -> {
            try {
                // 这里groupId作为前缀
                if (clientId.startsWith(groupId)) {
                    sseEmitterWrap.getSseEmitter().send(message, MediaType.APPLICATION_JSON);
                    sseEmitterWrap.refreshConnectTime();
                }
            } catch (IOException e) {
                log.error("sse组播发送消息异常，groupId={}", groupId, e);
                removeClientId(clientId);
            }
        });
    }

    /**
     * 移除clientId
     * @param clientId
     */
    public static void removeClientId(String clientId) {
        SseEmitterWrap sseEmitterWrap = sseEmitterMap.remove(clientId);
        if (sseEmitterWrap != null) {
            sseEmitterWrap.getSseEmitter().complete(); // 关闭连接
            log.info("sse删除clientId={}", clientId);
        }
    }

    /**
     * 获取所有的clientId集合
     * @return
     */
    public static List<String> getClientIds() {
        return new ArrayList<>(sseEmitterMap.keySet());
    }

    /**
     * 获取当前连接总数
     * @return
     */
    public static int getConnectTotal() {
        return sseEmitterMap.size();
    }

    /**
     * 是否存在clientId true是
     * @param clientId
     * @return
     */
    public static boolean isExistClientId(String clientId) {
        return sseEmitterMap.containsKey(clientId);
    }

    /**
     * 删除过期连接
     * @param minute 分钟
     */
    public static void removeTimeout(int minute) {
        sseEmitterMap.forEach((clientId, sseEmitterWrap) -> {
            Date connectTime = sseEmitterWrap.getConnectTime();
            Date nowTime = new Date();

            connectTime = DateTimeUtils.plusMinutes(connectTime, minute); // 连接时间+minute分钟
            if (DateTimeUtils.isAfter(nowTime, connectTime)) { // 当前时间>connectTime 说明连接超时，释放内存连接
                removeClientId(clientId);
            }
        });
    }

    /**
     * 断开SSE连接时的回调
     * @param clientId
     * @return
     */
    private static Runnable completionCallBack(String clientId) {
        return () -> {
            log.info("sse结束连接，clientId={}", clientId);
            removeClientId(clientId);
        };
    }

    /**
     * 连接超时时回调触发
     * @param clientId
     * @return
     */
    private static Runnable timeOutCallBack(String clientId) {
        return () -> {
            log.info("sse连接超时，clientId={}", clientId);
            removeClientId(clientId);
        };
    }

    /**
     * 连接报错时回调触发。
     * @param clientId
     * @return
     */
    private static Consumer<Throwable> errorCallBack(String clientId) {
        return throwable -> {
            log.error("sse连接异常，clientId={}", clientId);
            removeClientId(clientId);
        };
    }

    // SseEmitter包装
    private static class SseEmitterWrap {

        private final SseEmitter sseEmitter;
        private Date connectTime; // 连接时间

        public SseEmitterWrap(SseEmitter sseEmitter) {
            this.sseEmitter = sseEmitter;
            this.connectTime = new Date();
        }

        public SseEmitter getSseEmitter() {
            return sseEmitter;
        }

        public Date getConnectTime() {
            return connectTime;
        }

        // 刷新连接时间
        public void refreshConnectTime() {
            this.connectTime = new Date();
        }
    }
}
