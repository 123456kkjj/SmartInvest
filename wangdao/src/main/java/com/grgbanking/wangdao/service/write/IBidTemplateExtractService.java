package com.grgbanking.wangdao.service.write;

import com.grgbanking.wangdao.domain.param.write.doc.BidTemplateExtractRequest;
import com.grgbanking.wangdao.domain.param.write.doc.BidTemplateExtractResult;
import org.springframework.http.ResponseEntity;

/**
 * 招标文件 - 投标文件模板抽取服务
 *
 * @author ryan
 */
public interface IBidTemplateExtractService {

    /**
     * 从招标文件(.docx/.doc)中抽取"投标文件格式/模板"部分，生成新的 .docx，
     * 按源文件名重命名后存入 MinIO
     *
     * @param request 抽取请求
     * @return 抽取结果(文件id + 文件名 + 访问地址)
     */
    BidTemplateExtractResult extractBidTemplate(BidTemplateExtractRequest request);

    /**
     * 获取(下载)已存入 MinIO 的抽取结果文件
     *
     * @param fileId 文件id
     * @return 文件流响应
     */
    ResponseEntity<byte[]> getBidTemplate(Long fileId);

    /**
     * 删除已存入 MinIO 的抽取结果文件
     *
     * @param fileId 文件id
     */
    void deleteBidTemplate(Long fileId);

}
