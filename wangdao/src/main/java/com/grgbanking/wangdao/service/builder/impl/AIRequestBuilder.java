package com.grgbanking.wangdao.service.builder.impl;

import cn.hutool.json.JSONUtil;
import com.grgbanking.wangdao.domain.param.chat.ChatRequestBuildParam;
import com.grgbanking.wangdao.service.builder.IChatRequestBuilder;
import com.grgbanking.wangdao.domain.model.ChatAssistant;
import com.grgbanking.wangdao.domain.param.chat.ChatQuestionRequest;
import com.grgbanking.wangdao.domain.param.magileai.ApiAIRequest;
import com.grgbanking.wangdao.service.chat.IChatRecordService;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2025-04-24 14:18
 */
public class AIRequestBuilder implements IChatRequestBuilder {

    @Override
    public String getQuestionUrl(ChatQuestionRequest request, ChatAssistant app) {
        return app.getQuestionUrl();
    }

    @Override
    public String buildRequest(ChatQuestionRequest request, IChatRecordService chatRecordService, ChatRequestBuildParam param) {
        return JSONUtil.toJsonStr(new ApiAIRequest(request.getQuestion(), request.getType()));
    }
}