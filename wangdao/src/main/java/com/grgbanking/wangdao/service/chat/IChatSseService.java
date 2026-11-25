package com.grgbanking.wangdao.service.chat;

import com.alibaba.fastjson2.JSONObject;
import com.grgbanking.wangdao.domain.param.chat.AssistantQuestionRequest;
import com.grgbanking.wangdao.domain.param.chat.ChatKeywordRequest;
import com.grgbanking.wangdao.domain.param.chat.ChatQuestionResponse;

/**
 * 问答服务
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
public interface IChatSseService {

    /**
     * 问答
     * @param request 问答参数
     * @return 问答响应
     */
    ChatQuestionResponse question(AssistantQuestionRequest request);

    /**
     * 关联词
     * @param request 关联词参数
     * @return 关联词响应
     */
    JSONObject keyword(ChatKeywordRequest request);

}
