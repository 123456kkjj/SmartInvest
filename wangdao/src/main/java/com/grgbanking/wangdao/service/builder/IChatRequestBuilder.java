package com.grgbanking.wangdao.service.builder;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.grgbanking.wangdao.domain.model.ChatAssistant;
import com.grgbanking.wangdao.domain.param.chat.ChatQuestionRequest;
import com.grgbanking.wangdao.domain.param.chat.ChatRequestBuildParam;
import com.grgbanking.wangdao.service.chat.IChatRecordService;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2025-04-24 14:13
 */
public interface IChatRequestBuilder {

    /**
     * 获取最后[SEP]符号内是数据
     * @param responseBody
     * @return
     */
     default String lastResponseBody(String responseBody) {
        if (StringUtils.isNotEmpty(responseBody) && responseBody.contains("[SEP]")) {
            String[] bodys = responseBody.split("\\[SEP\\]");
            responseBody = bodys[bodys.length - 1];
        }
        return responseBody;
    }

    String getQuestionUrl(ChatQuestionRequest request, ChatAssistant app);

    String buildRequest(ChatQuestionRequest request, IChatRecordService chatRecordService, ChatRequestBuildParam param);
}
