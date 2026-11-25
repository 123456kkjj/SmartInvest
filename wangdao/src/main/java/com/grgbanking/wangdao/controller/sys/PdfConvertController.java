package com.grgbanking.wangdao.controller.sys;

import com.grgbanking.wangdao.service.system.IPdfConvertService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import static org.springframework.http.MediaType.APPLICATION_PDF_VALUE;
import static org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE;

/**
 * 管理 - 文件转 PDF（基于 Gotenberg）
 *
 * @author qoder
 */
@Api(tags = "管理 - 文件转PDF")
@RestController
@RequestMapping("/manage/sys/pdf")
@RequiredArgsConstructor
@Slf4j
public class PdfConvertController {

    private final IPdfConvertService pdfConvertService;

    @ApiOperation(value = "文件转PDF并返回PDF流", consumes = MULTIPART_FORM_DATA_VALUE, produces = APPLICATION_PDF_VALUE)
    @PostMapping("/convert")
    public ResponseEntity<byte[]> convertToPdf(
            @ApiParam(name = "file", value = "待转换文件", required = true)
            @RequestPart("file") MultipartFile file) {

        byte[] pdfBytes = pdfConvertService.convertToPdf(file);

        String pdfFileName = FilenameUtils.getBaseName(file.getOriginalFilename()) + ".pdf";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        try {
            headers.add(HttpHeaders.CONTENT_DISPOSITION,
                    "inline;filename=" + URLEncoder.encode(pdfFileName, StandardCharsets.UTF_8.toString()));
        } catch (UnsupportedEncodingException e) {
            log.error("设置文件名异常", e);
        }
        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }

}