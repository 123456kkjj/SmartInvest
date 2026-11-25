package com.grgbanking.wangdao.service.builder.impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.google.common.collect.Lists;
import com.grgbanking.wangdao.base.constant.Constants;
import com.grgbanking.wangdao.domain.param.chat.ChatRequestBuildParam;
import com.grgbanking.wangdao.service.builder.IChatRequestBuilder;
import com.grgbanking.wangdao.domain.model.ChatAssistant;
import com.grgbanking.wangdao.domain.model.ChatRecord;
import com.grgbanking.wangdao.domain.param.chat.ChatQuestionRequest;
import com.grgbanking.wangdao.domain.param.magileai.ApiGiRequest;
import com.grgbanking.wangdao.service.chat.IChatRecordService;

import java.util.List;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2025-04-24 14:18
 */
public class GIRequestBuilder implements IChatRequestBuilder {

    private List<String> getHistory(IChatRecordService chatRecordService, String chatNo){
        List<String> massageList = Lists.newArrayList();
        if (StringUtils.isBlank(chatNo)) {
            return massageList;
        }

        //2.1 获取最新历史记录
        ChatRecord chatRecord = chatRecordService.getOne(Wrappers.<ChatRecord>lambdaQuery()
                .eq(ChatRecord::getChatNo, chatNo)
                .isNotNull(ChatRecord::getAnswer)
                .orderByDesc(ChatRecord::getCreateTime)
                .last("LIMIT 1")
        );
        //2.2 构建历史消息列表
        if (chatRecord != null) {
            String responseBody = chatRecord.getAnswer();
            if (StringUtils.isNotBlank(responseBody)) {
                String sep = "[SEP]";
                if (responseBody.contains(sep)) {
                    responseBody = responseBody.replace(sep, "");
                }
                JSONObject jsonObject = JSON.parseObject(responseBody);
                //2.2.1 获取response中的content内容
                JSONArray respObject = jsonObject.getJSONArray("response");
                if (respObject != null) {
                    String content = null;
                    String contentStr = "content";
                    JSONObject contentObject = (JSONObject) respObject.get(0);
                    if (contentObject.containsKey(contentStr)) {
                        content = contentObject.getString(contentStr);
                    }
                    //2.2.2 获取message中的json列表
                    JSONArray messageArray = jsonObject.getJSONArray("message");
                    if (StringUtils.isNotBlank(content)) {
                        JSONObject newParam = new JSONObject();
                        newParam.put("role", "assistant");
                        newParam.put("content", content);
                        messageArray.add(newParam);
                    }
                    massageList = JSON.parseArray(messageArray.toJSONString(), String.class);
                }
            }
        }
        return massageList;
    }

    @Override
    public String getQuestionUrl(ChatQuestionRequest request, ChatAssistant app) {
        if (Constants.STR_ONE.equals(request.getReqType())) {
            return app.getQuestionDataUrl();
        }
        return app.getQuestionUrl();
    }

    @Override
    public String buildRequest(ChatQuestionRequest request, IChatRecordService chatRecordService, ChatRequestBuildParam param) {
        List<String> history = this.getHistory(chatRecordService, request.getChatNo());

        return JSONUtil.toJsonStr(new ApiGiRequest(request.getQuestion(), request.getType(), history));
    }
}