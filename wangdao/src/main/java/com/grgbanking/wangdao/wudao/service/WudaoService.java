package com.grgbanking.wangdao.wudao.service;

import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.wudao.entity.dto.WDConfigDto;
import com.grgbanking.wangdao.wudao.entity.vo.req.*;
import com.grgbanking.wangdao.wudao.entity.vo.resp.ChatDetailResp;
import com.grgbanking.wangdao.wudao.entity.vo.resp.ChatListResp;
import com.grgbanking.wangdao.wudao.entity.vo.resp.CreateChatResp;
import com.grgbanking.wangdao.wudao.entity.vo.resp.FileUploadResp;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * @company 广州广电运通智能科技有限公司
 * @ClassName WudaoService
 * @Description
 * @Author xiaoma
 * @Date 2025/4/30 13:47
 * @Version 1.0
 */
public interface WudaoService {


    Flux<ServerSentEvent<String>> sendMsg(ChatReq req);

    Flux<ServerSentEvent<String>> sendMsgV2(ChatReq req);


    CreateChatResp createChat(CreateChatReq req, WDConfigDto wdConfigInfo);


    RPage<ChatListResp> chatList(ChatListReq req);

    RPage<ChatDetailResp> chatDetail(ChatDetailReq req);

    void deleteChat(ChatDeleteReq req);

    void chatStop(ChatStopReq req);


    List<String> recommendQuestion(RecommendQuestionReq req);


    /**
     * 获取悟道推荐问题
     * @param wdConfigInfo
     * @param messageId
     * @param userId
     * @return
     */
    List<String> getWDRecommendQuestion(WDConfigDto wdConfigInfo, String messageId, String userId);


    /**
     * 获取服务推荐问题
     * @param userId
     * @param question
     * @return
     */
    List<String> getServiceRecommendQuestion(WDConfigDto wdConfigInfo, String userId, String question);


    /**
     * 文件上传
     * @param req
     * @return
     */
    FileUploadResp fileUpload(FileUploadReq req);
}
