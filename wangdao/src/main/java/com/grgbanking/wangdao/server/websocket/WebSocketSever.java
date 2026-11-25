package com.grgbanking.wangdao.server.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author hsheng
 * @description: TODO
 * @date 2023/9/12 14:04
 */
@ServerEndpoint("/ws/connect/{clientId}")
@Component
@Slf4j
public class WebSocketSever {

    /**
     * clientId的Session对象映射集
     */
    private static Map<String, Session> sessionMap = new ConcurrentHashMap<>();

    /**
     * 建立WebSocket连接
     * @param session
     * @param clientId 客户端id（唯一）
     */
    @OnOpen
    public void onOpen(Session session, @PathParam(value = "clientId") String clientId) {
        if (!StringUtils.hasLength(clientId)) {
            throw new RuntimeException("clientId不能为空");
        }
        Session _session = sessionMap.get(clientId);
        if (Objects.isNull(_session)) {
            sessionMap.put(clientId, session);
        }
        log.info("创建ws连接成功，当前连接总数={}，clientId={}", sessionMap.size(), clientId);
    }

    /**
     * 接收客户端消息
     * @param message 接收的消息
     */
    @OnMessage
    public void onMessage(String message, Session session) {
        log.info("ws收到客户端发来的消息：{}", message);
    }

    /**
     * 发生错误
     * @param throwable
     */
    @OnError
    public void onError(Throwable throwable) {
        log.error("ws连接异常", throwable);
    }

    /**
     * 连接关闭
     */
    @OnClose
    public void onClose(@PathParam(value = "clientId") String clientId, Session session) {
        sessionMap.remove(clientId);
        log.info("ws关闭连接，删除clientId={}", clientId);
    }

    /**
     * 给指定clientId发消息
     * @param clientId - 客户端id（唯一）
     * @param message   - 消息文本
     */
    public static void sendMessage(String clientId, String message) {
        if (sessionMap.containsKey(clientId)) {
            try {
                // session.getAsyncRemote().sendText(message); // 异步发送消息
                sessionMap.get(clientId).getBasicRemote().sendText(message);
            } catch (IOException e) {
                log.error("ws发送消息异常，clientId={}", clientId, e);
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
        sessionMap.forEach((clientId, session) -> {
            try {
                // session.getAsyncRemote().sendText(message); // 异步发送消息
                session.getBasicRemote().sendText(message);
            } catch (IOException e) {
                log.error("ws广播发送消息异常，clientId={}", clientId, e);
                removeClientId(clientId);
            }
        });
    }

    /**
     * 移除clientId
     * @param clientId
     */
    public static void removeClientId(String clientId) {
        sessionMap.remove(clientId);
        log.info("ws删除clientId={}", clientId);
    }

    /**
     * 是否存在clientId true是
     * @param clientId
     * @return
     */
    public static boolean isExistClientId(String clientId) {
        return sessionMap.containsKey(clientId);
    }
}
