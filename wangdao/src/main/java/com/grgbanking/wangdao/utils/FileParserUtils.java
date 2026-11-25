package com.grgbanking.wangdao.utils;

import cn.hutool.core.date.StopWatch;
import cn.hutool.core.io.file.FileNameUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.http.HttpException;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpStatus;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2025-06-17 15:40
 */
@Slf4j
public class FileParserUtils {

    private static final Integer DEFAULT_TIMEOUT = 1000 * 60 * 30;

    /**
     * 文件内容识别
     * @param requestId 请求ID
     * @param requestPath 请求路径
     * @param urlType 文件类型  0：url，1：local，2：base64，3：stream
     * @param originalFilename 文件完整命（带后缀）
     * @param fileData 文件地址或base64
     * @return
     */
    public static String parserFileBack(String requestId, String requestPath, Integer urlType, String originalFilename, String fileData) {

        Assert.notBlank(originalFilename, "文件名错误");
        Assert.notBlank(fileData, "文件数据读取失败");

        String fileName = FileNameUtil.getName(originalFilename);
        String extName = FileNameUtil.extName(originalFilename);

        JSONObject requestBody = new JSONObject();
        requestBody.put("RequestId", requestId);
        requestBody.put("UrlType", urlType);
        requestBody.put("FileUrl", fileData);
        requestBody.put("FileType", extName);
        requestBody.put("FileName", fileName);
        requestBody.put("ParseMode", "auto");

        log.info("[文件解析] 请求 {} ===> {} \n{}", requestId, requestPath, requestBody);
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        HttpResponse response = null;
        try {
            response = HttpUtil.createPost(requestPath).body(requestBody.toString()).timeout(DEFAULT_TIMEOUT).execute();
        } catch (Exception e) {
            log.error("[文件解析] 请求 {} ===> {}, 失败\n{}", requestId, requestPath, requestBody, e);
            Assert.isTrue(Boolean.FALSE, "文件解析服务请求失败");
        }

        int responseStatus = response.getStatus();
        String responseBody = response.body();

        stopWatch.stop();
        log.info("[文件解析] 响应 {} <=== {} [{} - {}s]\n{}", requestId, requestPath, responseStatus, stopWatch.getTotalTimeSeconds(), responseBody);
        Assert.isTrue(HttpStatus.HTTP_OK == responseStatus, "文件解析服务响应失败");

        Assert.notBlank(responseBody, "文件解析服务内容错误");

        return responseBody;
    }

    public static String parserFile(String requestId, String requestPath, Integer urlType, String originalFilename, String fileData) {
        // 参数校验
        Assert.notBlank(originalFilename, "文件名不能为空");
        Assert.notBlank(fileData, "文件数据不能为空");
        Assert.notBlank(requestPath, "请求路径不能为空");
        Assert.notNull(urlType, "URL类型不能为空");

        // 提取文件名和扩展名
        String fileName = FileNameUtil.getName(originalFilename);
        String extName = FileNameUtil.extName(originalFilename);

        // 构建请求体
        JSONObject requestBody = new JSONObject();
        requestBody.put("RequestId", requestId);
        requestBody.put("UrlType", urlType);
        requestBody.put("FileUrl", fileData);
        requestBody.put("FileType", extName);
        requestBody.put("FileName", fileName);
        requestBody.put("ParseMode", "auto");

        log.info("[文件解析] 请求 {} ===> {} \n{}", requestId, requestPath, requestBody);

        StopWatch stopWatch = new StopWatch();
        stopWatch.start();

        int responseStatus;
        String responseBody;

        try {
            // 创建HTTP请求并设置超时
            HttpResponse response = HttpUtil.createPost(requestPath)
                    .body(requestBody.toString())
                    .timeout(DEFAULT_TIMEOUT) // 20分钟超时
                    .execute();

            stopWatch.stop();

            // 响应处理
            responseStatus = response.getStatus();
            responseBody = response.body();

            log.info("[文件解析] 响应 {} <=== {} [{} - {}s]\n{}",
                    requestId, requestPath, responseStatus,
                    stopWatch.getTotalTimeSeconds(), responseBody);

        } catch (HttpException e) {
            stopWatch.stop();
            // 处理HTTP协议级别异常
            String errorMsg = "[文件解析] HTTP协议异常: " + e.getMessage();
            log.error(errorMsg, e);
            throw new RuntimeException(errorMsg, e);
        } catch (UncheckedIOException e) {
            stopWatch.stop();
            // 处理IO异常(可能包含超时)
            if (e.getCause() instanceof SocketTimeoutException) {
                String errorMsg = String.format("[文件解析] 请求超时 (%s秒)", stopWatch.getTotalTimeSeconds());
                log.error(errorMsg, e);
                throw new RuntimeException(errorMsg, e);
            } else if (e.getCause() instanceof ConnectException) {
                String errorMsg = "[文件解析] 无法连接到服务: " + requestPath;
                log.error(errorMsg, e);
                throw new RuntimeException(errorMsg, e);
            } else {
                String errorMsg = "[文件解析] IO异常: " + e.getMessage();
                log.error(errorMsg, e);
                throw new RuntimeException(errorMsg, e);
            }
        } catch (Exception e) {
            stopWatch.stop();
            String errorMsg = "[文件解析] 未知异常: " + e.getMessage();
            log.error(errorMsg, e);
            throw new RuntimeException(errorMsg, e);
        }

        // 响应状态码校验
        Assert.isTrue(HttpStatus.HTTP_OK == responseStatus, "文件解析服务响应错误");

        // 响应体校验
        Assert.notBlank(responseBody, "文件解析服务响应内容为空");


        return responseBody;
    }
}
