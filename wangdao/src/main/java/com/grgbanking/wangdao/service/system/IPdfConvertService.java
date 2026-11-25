package com.grgbanking.wangdao.service.system;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件转 PDF Service（基于 Gotenberg）
 *
 * @author qoder
 */
public interface IPdfConvertService {

    /**
     * 将上传的文件转换为 PDF 字节数组
     *
     * @param file 待转换文件（docx/xlsx/pptx/odt/txt 等）
     * @return PDF 文件字节数组
     */
    byte[] convertToPdf(MultipartFile file);

    /**
     * 将文件字节数组转换为 PDF 字节数组
     *
     * @param fileBytes 待转换文件字节数组
     * @param fileName  文件名（含扩展名，Gotenberg 依据扩展名判断类型）
     * @return PDF 文件字节数组
     */
    byte[] convertToPdf(byte[] fileBytes, String fileName);

}