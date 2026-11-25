package com.grgbanking.wangdao.service.write;

import com.grgbanking.wangdao.domain.param.write.ai.*;
import com.grgbanking.wangdao.domain.param.write.doc.*;
import com.grgbanking.wangdao.domain.param.write.proofread.WriteProofreadAIReq;
import com.grgbanking.wangdao.domain.param.write.proofread.WriteProofreadAIResp;
import com.grgbanking.wangdao.domain.param.write.template.WriteTemplateWatchAIData;
import com.grgbanking.wangdao.domain.param.write.template.WriteTemplateWatchWebReq;
import org.springframework.http.codec.ServerSentEvent;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * 问答写作记录
 * @author ryan
 * @version 1.0
 * @time 2023/12/26
 */
public interface IWriteAIService {

    /**
     * 生成摘要
     * @param req 参数
     * @return 结果
     */
    WriteSummaryWebResp summary(WriteSummaryWebReq req);

    /**
     * 生成大纲
     * @param req 参数
     * @return 结果
     */
    WriteOutlineWebResp outlineGenerate(WriteOutlineWebReq req);

    /**
     * 保存大纲
     * @param req 参数
     * @return 是否成功
     */
    Boolean outlineSave(WriteOutlineSaveReq req);

    /**
     * 生成文章
     * @param req  参数
     */
    Flux<ServerSentEvent<String>> article(WriteArticleWebReq req);

    /**
     * 文章润色
     * @param req  参数
     */
    Flux<ServerSentEvent<String>> modify(WriteModifyRequest req);

    /**
     * 写作AI助手
     * @param req
     * @return
     */
    Flux<ServerSentEvent<String>> aiChat(WriteChatReq req);

    /**
     * 文章校对
     * @param request
     * @return
     */
    WriteProofreadAIResp proofread(WriteProofreadAIReq request);

    /**
     * 基于模板写作
     * @param req
     * @return
     */
    List<WriteTemplateWatchAIData> writeWithTemplate(WriteTemplateWatchWebReq req);

    /**
     * 关键词生成
     * @param req
     * @return
     */
    List<String> keywordsGenerate(WriteKeywordsGenerateAIReq req);

    /**
     * 终止推流
     * @param writeId
     */
    void streamStop(String writeId);

    /**
     * 保存文档
     * @param request
     */
    void saveContent(WriteDocSaveReq request);


    /**
     * 预览文档
     * @param fileId
     * @return
     */
    /*String preview(Long fileId) throws IOException;*/
}
