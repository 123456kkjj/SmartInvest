package com.grgbanking.wangdao.server.adapter;

import com.grgbanking.wangdao.server.sse.SseServer;
import com.grgbanking.wangdao.server.websocket.WebSocketSever;

/**
 * @author hsheng
 * @description: TODO
 * @date 2023/9/12 16:14
 */
public final class WebServerAdapter {

    private WebServerAdapter() {}

    private final static int CLIENT_ID_WS_LENGTH = 8;

    /**
     * 发送消息
     * @param clientId
     * @param message
     */
    public static void sendMessage(String clientId, String message) {
        if (clientId.length() == CLIENT_ID_WS_LENGTH) {
            WebSocketSever.sendMessage(clientId, message);
        } else {
            SseServer.sendMessage(clientId, message);
        }
    }

    /**
     * 广播消息
     * @param message
     */
    public static void broadcastSendMessage(String message) {
        WebSocketSever.broadcastSendMessage(message);
        SseServer.broadcastSendMessage(message);
    }

    /**
     * 检测clientId是否存在
     * @param clientId
     * @return
     */
    public static boolean isExistClientId(String clientId) {
        return SseServer.isExistClientId(clientId);
    }
}
