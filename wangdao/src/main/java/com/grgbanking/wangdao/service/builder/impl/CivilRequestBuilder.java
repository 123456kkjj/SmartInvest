package com.grgbanking.wangdao.service.builder.impl;

import cn.hutool.core.collection.CollUtil;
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
import com.grgbanking.wangdao.domain.param.magileai.ApiCivilRequest;
import com.grgbanking.wangdao.service.chat.IChatRecordService;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2025-04-24 14:18
 */
public class CivilRequestBuilder implements IChatRequestBuilder {

    private int historyLimit;

    public CivilRequestBuilder(int historyLimit) {
        this.historyLimit = historyLimit;
    }

    private List<List<String>> getHistory(IChatRecordService chatRecordService, String chatNo, Integer limitCount){
        if (StringUtils.isBlank(chatNo)) {
            return Lists.newArrayList();
        }
        List<ChatRecord> list = chatRecordService.list(Wrappers.<ChatRecord>lambdaQuery()
                .eq(ChatRecord::getChatNo, chatNo)
                .orderByDesc(ChatRecord::getCreateTime)
                .last("LIMIT " + limitCount)
        );
        List<List<String>>  history = list.stream().map(a -> {
            String dbQuestion = a.getQuestion();
            String dbAnswer = "";
            String responseBody = a.getAnswer();
            if (StringUtils.isNotBlank(responseBody)) {
                JSONObject jsonObject = JSON.parseObject(lastResponseBody(responseBody));

                JSONArray response = jsonObject.getJSONArray("response");
                if (Objects.isNull(response) || response.size() == 0) {
                    dbAnswer = "";
                } else {
                    dbAnswer = Optional.ofNullable(response.getJSONObject(0).getString("content")).orElse("");
                }
            }
            return Lists.newArrayList(dbQuestion, dbAnswer);
        }).collect(Collectors.toList());

        // 去掉空回答问题
        return history.stream()
                .filter(answers -> CollUtil.isNotEmpty(answers) && StringUtils.isNotBlank(answers.get(1)))
                .collect(Collectors.toList());
    }

    @Override
    public String getQuestionUrl(ChatQuestionRequest request, ChatAssistant app) {
        if (Constants.STR_ONE.equals(request.getReqType())) {
            return app.getNormalModelUrl();
        }
        return app.getQuestionUrl();
    }

    @Override
    public String buildRequest(ChatQuestionRequest request, IChatRecordService chatRecordService, ChatRequestBuildParam param) {
        List<List<String>> history = this.getHistory(chatRecordService, request.getChatNo(), historyLimit);
        // 构建请求类
        ApiCivilRequest apiRequest = new ApiCivilRequest();
        apiRequest.setQuestion(request.getQuestion());
        apiRequest.setHistory(history);
        apiRequest.setDomain_list(request.getDomainList());
        apiRequest.setDepartment(request.getDepartment());
        return JSONUtil.toJsonStr(apiRequest);
    }
}