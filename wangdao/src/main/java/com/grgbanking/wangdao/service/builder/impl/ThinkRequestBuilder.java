package com.grgbanking.wangdao.service.builder.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.google.common.collect.Lists;
import com.grgbanking.wangdao.domain.param.chat.ChatRequestBuildParam;
import com.grgbanking.wangdao.domain.param.magileai.ApiThinkHistory;
import com.grgbanking.wangdao.domain.param.magileai.ApiThinkRequest;
import com.grgbanking.wangdao.service.builder.IChatRequestBuilder;
import com.grgbanking.wangdao.domain.model.ChatAssistant;
import com.grgbanking.wangdao.domain.model.ChatRecord;
import com.grgbanking.wangdao.domain.param.chat.ChatQuestionRequest;
import com.grgbanking.wangdao.service.chat.IChatRecordService;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2025-04-24 14:18
 */
@Slf4j
public class ThinkRequestBuilder implements IChatRequestBuilder {

    private int historyLimit;

    public ThinkRequestBuilder(int historyLimit) {
        this.historyLimit = historyLimit;
    }

    private List<ApiThinkHistory> getHistory(IChatRecordService chatRecordService, String chatNo){

        if (StringUtils.isBlank(chatNo)) {
            return Lists.newArrayList();
        }

        List<ChatRecord> list = chatRecordService.list(Wrappers.<ChatRecord>lambdaQuery()
                .eq(ChatRecord::getChatNo, chatNo)
                .orderByDesc(ChatRecord::getCreateTime)
                .last("LIMIT " + historyLimit)
        );

        List<ApiThinkHistory> history = list.stream().sorted(Comparator.comparingLong(ChatRecord::getId)).map(a -> {
            String uid = a.getId().toString();
            String dbQuestion = a.getQuestion();
            if (dbQuestion.equals("-")) {
                dbQuestion = "";
            }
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
            JSONArray webContentArray = new JSONArray();
            JSONArray docContentArray = new JSONArray();

            String webContent = a.getWebContent();
            if (StringUtils.isNotBlank(webContent)) {
                try {
                    webContentArray = JSON.parseArray(webContent);
                } catch (Exception e) {
                    log.error("[联想模型] 历史记录 - 转换webContent失败： id-{}", a.getId());
                }
            }

            String fileContent = a.getFileContent();
            if (StringUtils.isNotBlank(fileContent)) {
                try {
                    docContentArray = JSON.parseArray(fileContent);
                } catch (Exception e) {
                    log.error("[联想模型] 历史记录 - 转换fileContent失败： id-{}", a.getId());
                }
            }

            return new ApiThinkHistory(uid, dbQuestion, dbAnswer, webContentArray, docContentArray);
        }).collect(Collectors.toList());

        // 去掉空回答问题
        return history.stream()
                .filter(answers -> StrUtil.isNotBlank(answers.getAnswer()))
                .collect(Collectors.toList());
    }

    @Override
    public String getQuestionUrl(ChatQuestionRequest request, ChatAssistant app) {
        if (request.isDeepThinkFlag()) {
            return app.getDeepThinkUrl();
        }
        return app.getQuestionUrl();
    }

    @Override
    public String buildRequest(ChatQuestionRequest request, IChatRecordService chatRecordService, ChatRequestBuildParam param) {
        List<ApiThinkHistory> history = this.getHistory(chatRecordService, request.getChatNo());

        ApiThinkRequest apiRequest = new ApiThinkRequest();
        apiRequest.setUid(param.getRequestId());
        apiRequest.setQuery(request.getQuestion());
        apiRequest.setModel_code(param.getModelCode());
        apiRequest.setWeb_content(param.getWebContent());
        apiRequest.setDoc_content(param.getFileContent());
        apiRequest.setHistory(history);
        return JSONUtil.toJsonStr(apiRequest);
    }
}