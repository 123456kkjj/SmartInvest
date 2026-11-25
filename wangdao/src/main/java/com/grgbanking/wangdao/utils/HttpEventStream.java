package com.grgbanking.wangdao.utils;

import lombok.extern.slf4j.Slf4j;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

@Slf4j
public final class HttpEventStream {
    public static void stream(HttpServletResponse response, Object message) throws IOException {
        if(response == null){
            return;
        }
        response.setContentType("text/event-stream");
        response.setCharacterEncoding("UTF-8");
        // 获取PrintWriter用于发送响应数据
        PrintWriter out = response.getWriter();
        // 向客户端发送数据
        out.write("event: message\n");
        out.write("data:" + message + "\n\n");
        out.flush();
    }

    public static void blocking(HttpServletResponse response, String jsonString) throws IOException {
        if(response == null){
            return;
        }
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        // 获取PrintWriter用于发送响应数据
        PrintWriter out = response.getWriter();
        // 向客户端发送数据
        out.write(jsonString);
        out.flush();
    }

    public static void stream(HttpServletResponse response, Object message, String event) throws IOException {
        if(response == null){
            return;
        }
        response.setContentType("text/event-stream");
        response.setCharacterEncoding("UTF-8");
        // 获取PrintWriter用于发送响应数据
        PrintWriter out = response.getWriter();
        // 向客户端发送数据
        out.write("event: " + event + "\n");
        out.write("data:" + message + "\n\n");
        out.flush();
    }

    public static void closeStream(HttpServletResponse response) {
        PrintWriter out = null;
        try {
            out = response.getWriter();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        out.close();
    }
}
