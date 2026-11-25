package com.grgbanking.wangdao.service.app;

import com.grgbanking.wangdao.domain.param.file.WDFileUploadReq;
import com.grgbanking.wangdao.domain.param.app.*;
import com.grgbanking.wangdao.domain.param.file.WDFileUploadResponse;
import org.springframework.http.codec.ServerSentEvent;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * 悟道问答相关业务
 */
public interface IWDChatService {

    Flux<ServerSentEvent<String>> sendMsg(WDConversationChatReq req);

    WDConversationCreateResp createConversation(WDConversationCreateReq req);

    List<WDConversationListResp> conversationList(WDConversationListReq req);

    List<WDConversationDetailResp> conversationDetail(WDConversationDetailReq req);

    void deleteConversation(WDConversationDeleteReq req);

    void stopConversation(WDConversationStopReq req);

    WDFileUploadResponse fileUpload(WDFileUploadReq request);

    List<String> recommendQuestion(WDRecommendQuestionReq req);

    /**
     * 从悟道获取推荐问题列表
     * @param req 推荐问题配置信息
     * @return 推荐问题列表
     */
    List<String> getRecommendQuestion(WDRecommendQuestionReq req);

    /**
     * 从远程调用获取推荐问题列表
     * @param wdConfigInfo 推荐问题配置信息
     * @param userId 用户ID
     * @param question 问题
     * @return 推荐问题列表
     */
    List<String> getServiceRecommendQuestion(WDConfigDetailVO wdConfigInfo, String userId, String question);
}
