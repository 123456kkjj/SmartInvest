package com.grgbanking.wangdao.service.system.impl;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.grgbanking.wangdao.base.config.GotenbergPropertiesConfig;
import com.grgbanking.wangdao.base.exception.BaseException;
import com.grgbanking.wangdao.service.system.IPdfConvertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 文件转 PDF Service 实现（基于 Gotenberg）
 *
 * @author qoder
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PdfConvertServiceImpl implements IPdfConvertService {

    private final GotenbergPropertiesConfig gotenbergPropertiesConfig;

    @Override
    public byte[] convertToPdf(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BaseException("转换文件不能为空");
        }
        try {
            return convertToPdf(file.getBytes(), file.getOriginalFilename());
        } catch (IOException e) {
            log.error("读取待转换文件字节流异常", e);
            throw new BaseException("读取文件失败：" + e.getMessage());
        }
    }

    @Override
    public byte[] convertToPdf(byte[] fileBytes, String fileName) {
        if (fileBytes == null || fileBytes.length == 0) {
            throw new BaseException("转换文件不能为空");
        }
        String apiUrl = gotenbergPropertiesConfig.getLibreofficeConvertUrl();
        log.info("[Gotenberg] 文件转 PDF - 请求 ===> {}, fileName: {}, size: {}", apiUrl, fileName, fileBytes.length);
        try (HttpResponse response = HttpRequest.post(apiUrl)
                .form("files", fileBytes, fileName)
                .timeout(gotenbergPropertiesConfig.getTimeout())
                .execute()) {

            if (!response.isOk()) {
                String errorBody = response.body();
                log.error("[Gotenberg] 文件转 PDF 失败，状态码：{}，响应：{}", response.getStatus(), errorBody);
                throw new BaseException("文件转 PDF 失败，Gotenberg 返回状态码：" + response.getStatus());
            }

            byte[] pdfBytes = response.bodyBytes();
            log.info("[Gotenberg] 文件转 PDF - 响应 <=== 成功，PDF size: {}", pdfBytes == null ? 0 : pdfBytes.length);
            return pdfBytes;
        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            log.error("[Gotenberg] 文件转 PDF 请求异常", e);
            throw new BaseException("文件转 PDF 请求异常：" + e.getMessage());
        }
    }

}