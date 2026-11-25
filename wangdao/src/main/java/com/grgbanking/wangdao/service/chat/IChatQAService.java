package com.grgbanking.wangdao.service.chat;

import com.alibaba.fastjson2.JSONObject;
import com.grgbanking.wangdao.domain.param.chat.ChatKeywordRequest;
import com.grgbanking.wangdao.domain.param.chat.ChatQuestionRequest;
import com.grgbanking.wangdao.domain.param.chat.ChatQuestionResponse;

import javax.servlet.http.HttpServletResponse;

/**
 * 问答服务
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
public interface IChatQAService {

    /**
     * 应用-实时问答
     * @param request 问答参数
     * @return 问答响应
     */
    ChatQuestionResponse httpForApp(ChatQuestionRequest request);

    /**
     * 应用-流式问答
     *
     * @param request  问答参数
     * @param response
     * @return 问答响应
     */
    void streamForAssistant(ChatQuestionRequest request, HttpServletResponse response) throws InterruptedException;

    void streamStop(Long chatId);

    /**
     * 关联词
     * @param request 关联词参数
     * @return 关联词响应
     */
    JSONObject keyword(ChatKeywordRequest request);

    /**
     * 模型-流式问答
     *
     * @param request  问答参数
     * @param response
     * @return 问答响应
     */
    void streamForBot(ChatQuestionRequest request, HttpServletResponse response) throws InterruptedException;

}
