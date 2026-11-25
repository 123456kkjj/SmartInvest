package com.grgbanking.wangdao.base.config;

import ch.qos.logback.core.PropertyDefinerBase;
import com.grgbanking.wangdao.utils.SpringContextUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * @author hsheng
 * @description: TODO
 * @date 2023/9/5 14:05
 */
@Component
public class LocalPropertyConfig extends PropertyDefinerBase {

    @Value("${server.port:8080}")
    private String serverPort;

    @Value("${server.servlet.context-path:}")
    private String contextPath;

    @Override
    public String getPropertyValue() {
        return getLocalIp();
    }

    // 获取本机ip
    public String getLocalIp() {
        String localIp;
        try {
            localIp = InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            localIp = "127.0.0.1";
        }
        return localIp;
    }

    // 获取本机ip和服务端口
    public String getLocalIpAndPort() {
        return getLocalIp() + ":" + serverPort;
    }

    public String getServerPort() {
        return serverPort;
    }

    public String getContextPath() {
        return contextPath;
    }
}
