package com.grgbanking.wangdao.service.chat.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.StopWatch;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpStatus;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.IService;
import com.google.common.collect.Lists;
import com.grgbanking.wangdao.base.constant.*;
import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.base.security.AuthenticationContextHolder;
import com.grgbanking.wangdao.domain.model.ChatAssistant;
import com.grgbanking.wangdao.domain.model.ChatRecord;
import com.grgbanking.wangdao.domain.param.chat.AssistantQuestionRequest;
import com.grgbanking.wangdao.domain.param.chat.ChatKeywordRequest;
import com.grgbanking.wangdao.domain.param.chat.ChatQuestionResponse;
import com.grgbanking.wangdao.domain.param.magileai.*;
import com.grgbanking.wangdao.domain.param.textcheck.NeteaseTextCheckResponse;
import com.grgbanking.wangdao.mapper.ChatAssistantMapper;
import com.grgbanking.wangdao.server.sse.SseServer;
import com.grgbanking.wangdao.service.chat.IChatRecordService;
import com.grgbanking.wangdao.service.chat.IChatSseService;
import com.grgbanking.wangdao.service.chat.INeteaseTextCheckService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatSseServiceImpl implements IChatSseService {

    private final ChatAssistantMapper chatModelMapper;
    private final IChatRecordService baseService;
    private final INeteaseTextCheckService neteaseTextCheckService;
    private final WebClient.Builder webClientBuilder;

    private WebClient webClient;
    @PostConstruct
    private void init() {
        this.webClient = webClientBuilder.build();
    }

    /**
     * 获取流水号
     */
    private String getChatNo() {
        // 流水号格式为yyyyMMddHHmmssSSS+随机3位数
        return DateUtil.format(new Date(), DatePattern.PURE_DATETIME_MS_PATTERN).concat(RandomUtil.randomNumbers(3));
    }

    @Override
    public ChatQuestionResponse question(AssistantQuestionRequest request) {
        boolean firstQuestion = Boolean.FALSE;
        Long modelId = request.getModelId();
        String chatNo = request.getChatNo();
        String question = request.getQuestion();

        if (StringUtils.isBlank(chatNo)) {
            firstQuestion = Boolean.TRUE;
            chatNo = this.getChatNo();
        }

        ChatAssistant chatModel = chatModelMapper.selectById(modelId);
        Assert.notNull(chatModel, "助手错误");

        Long userId = AuthenticationContextHolder.getUserId();

        ChatRecord entity = new ChatRecord();
        entity.setChatNo(chatNo);
        entity.setModelId(modelId);
        entity.setQuestion(question);
        entity.setFirst(firstQuestion);
        entity.setUserId(userId);

        if (!request.isNoSave()) {
            boolean save = baseService.save(entity);
            Assert.isTrue(save, "提问失败");
        }

        Integer modelType = chatModel.getModelType();
        String questionUrl = chatModel.getQuestionUrl();
        Assert.notBlank(questionUrl, "助手未配置问题接口");
        String requestBody = null;
        request.setModelType(modelType);
        if (ModelTypeConstant.AI.equalsValue(modelType)) {
            // 通用大助手 增加历史对话
            ApiAIRequest apiAIRequest = new ApiAIRequest(question, request.getType());
            requestBody = JSONUtil.toJsonStr(apiAIRequest);

        } else if (ModelTypeConstant.COMMON.equalsValue(modelType)
                || ModelTypeConstant.THINK.equalsValue(modelType)
        ) {
            // 是否开启问题检测
            ChatQuestionResponse chatQuestionResponse = this.neteaseTextCheck(question, ChatStatusEnum.QUESTION.getCode(), request.isNoSave(), entity);
            if (Objects.nonNull(chatQuestionResponse)) {
                if (!request.isNoSave()) {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("message", chatQuestionResponse.getSensitive());
                    baseService.update(Wrappers.<ChatRecord>lambdaUpdate()
                            .set(ChatRecord::getAnswer, JSON.toJSONString(jsonObject))
                            .eq(ChatRecord::getId, entity.getId()));
                }
                return chatQuestionResponse;
            }
            // 通用大助手 增加历史对话
            List<List<String>> history = Lists.newArrayList();
            if (!firstQuestion) {
                history = this.getHistory(modelType, chatNo, 5);
            }

            ApiCommonRequest apiAIRequest = new ApiCommonRequest(question, history);
            requestBody = JSONUtil.toJsonStr(apiAIRequest);

        } else if (ModelTypeConstant.BANK.equalsValue(modelType)) {
            ApiBankQuestionRequest apiRequest = new ApiBankQuestionRequest(question);
            requestBody = JSONUtil.toJsonStr(apiRequest);
        } else if (ModelTypeConstant.GUOZI.equalsValue(modelType)) {
            ApiGuoZiQuestionRequest apiRequest = new ApiGuoZiQuestionRequest();
            apiRequest.setContent(request.getQuestion());
            apiRequest.setType(request.getType());
            requestBody = JSONUtil.toJsonStr(apiRequest);
        } else if (ModelTypeConstant.LEGAL.equalsValue(modelType)) {
            //历史对话
            List<List<String>> history = Lists.newArrayList();
            if (!firstQuestion) {
                history = this.getHistory(modelType, chatNo, 10);
            }

            ApiLegalQuestionRequest apiRequest = new ApiLegalQuestionRequest();
            apiRequest.setQuestion(request.getQuestion());
            apiRequest.setDomain_list(request.getDomainList());
            apiRequest.setHistory(history);
            requestBody = JSONUtil.toJsonStr(apiRequest);
        } else if (ModelTypeConstant.GI.equalsValue(modelType)) {
            //GI智能问答助手
            //1. 判断是求知识还是求数据，获取不同的url 默认求知识
            if (Constants.STR_ONE.equals(request.getReqType())) {
                questionUrl = chatModel.getQuestionDataUrl();
            }
            //2. 匹配历史消息
            List<String> massageList = Lists.newArrayList();
            if (!firstQuestion) {
                //2.1 获取最新历史记录
                ChatRecord chatRecord = baseService.getOne(Wrappers.<ChatRecord>lambdaQuery()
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
            }
            //3. 构建请求类
            ApiGiRequest apiGiRequest = new ApiGiRequest(question, request.getType(), massageList);
            requestBody = JSONUtil.toJsonStr(apiGiRequest);
            log.info("请求json：" + requestBody);
        }

        Assert.notBlank(requestBody, "参数错误");

        String responseBody = null;
        if (StringUtils.isBlank(request.getClientId()) || !SseServer.isExistClientId(request.getClientId())) {
            // 当clientId为空或未建立连接时 按请求应答方式处理
            String remark = null;
            try {
                responseBody = this.post(chatNo, questionUrl, requestBody);

                if (ModelTypeConstant.COMMON.equalsValue(modelType)) {
                    ChatQuestionResponse chatQuestionResponse = this.neteaseTextCheck(responseBody, ChatStatusEnum.ANSWER.getCode(), request.isNoSave(), entity);
                    if (Objects.nonNull(chatQuestionResponse)) {
                        if (!request.isNoSave()) {
                            JSONObject jsonObject = new JSONObject();
                            jsonObject.put("message", chatQuestionResponse.getSensitive());
                            baseService.update(Wrappers.<ChatRecord>lambdaUpdate()
                                    .set(ChatRecord::getAnswer, JSON.toJSONString(jsonObject))
                                    .eq(ChatRecord::getId, entity.getId()));
                        }
                        return chatQuestionResponse;
                    }
                }
            } catch (Exception e) {
                remark = e.getMessage();
                log.info("[提问] 算法接口请求失败：{}", e.getMessage());
            }

            if (!request.isNoSave()) {
                baseService.update(Wrappers.<ChatRecord>lambdaUpdate()
                        .set(ChatRecord::getAnswer, responseBody)
                        .set(ChatRecord::getRemark, remark)
                        .eq(ChatRecord::getId, entity.getId()));
            }
        } else {
            chatAnswer(request, questionUrl, requestBody, entity.getId(), modelType);
        }

        // 添加刷新逻辑
        if (Objects.nonNull(request.getHiddenId())) {
            this.refreshShowAnswerCount(entity, request.getHiddenId());
        }

        ChatQuestionResponse response = new ChatQuestionResponse();
        response.setDataId(entity.getId());
        response.setChatNo(request.isNoSave() ? null : chatNo);
        response.setAnswer(StringUtils.isNotBlank(responseBody) ? JSON.parseObject(responseBody) : null);
        return response;
    }

    /**
     * 关联词功能
     */
    @Override
    public JSONObject keyword(ChatKeywordRequest request) {
        Long modelId = request.getModelId();
        String keyword = request.getKeyword();
        String reqType = request.getReqType();
        Integer searchType = request.getType();

        ChatAssistant chatModel = chatModelMapper.selectById(modelId);
        if (Objects.isNull(chatModel)) {
            return null;
        }
        Integer modelType = chatModel.getModelType();

        if (ModelTypeConstant.COMMON.equalsValue(modelType)
                || ModelTypeConstant.WRITE.equalsValue(modelType)) {
            // 暂无关联词功能
            return null;
        }

        String keywordUrl = chatModel.getKeywordUrl();
        if (StringUtils.isBlank(keywordUrl) || keywordUrl.equals("null")) {
            log.info("[关键词] 助手{}未配置接口", modelId);
            return null;
        }

        ApiKeywordRequest apiRequest = new ApiKeywordRequest();
        apiRequest.setKeyword(keyword);
        apiRequest.setKeyword_search(searchType);
        apiRequest.setDomain(chatModel.getKeywordDomain());
        apiRequest.setDomain_list(request.getDomainList());
        if (StringUtils.isNotBlank(reqType)) {
            if(Constants.STR_ONE.equals(reqType)){
                apiRequest.setType("data");
            }else{//默认问知识
                apiRequest.setType("policy");
            }
        }

        String requestBody = JSONUtil.toJsonStr(apiRequest);

        String uuid = UUID.randomUUID().toString(true);
        String responseBody = null;
        try {
            responseBody = this.post(uuid, keywordUrl, requestBody);
        } catch (Exception e) {
            log.info("[关键词] 算法接口请求失败：{}", e.getMessage());
        }

        return StringUtils.isBlank(responseBody) ? null : JSON.parseObject(responseBody);
    }

    /**
     * 刷新回答次数
     *
     * @param entity
     * @param lastId
     */
    private void refreshShowAnswerCount(ChatRecord entity, Long lastId) {
        ChatRecord lastEntity = baseService.getById(lastId);
        // 设置 上一次 不展示
        baseService.update(Wrappers.<ChatRecord>lambdaUpdate()
                .set(ChatRecord::getShow, Boolean.FALSE)
                .eq(ChatRecord::getId, lastEntity.getId()));
        // 设置 本次 回答次数 +1
        Long answerCount = lastEntity.getAnswerCount() + 1;
        baseService.update(Wrappers.<ChatRecord>lambdaUpdate()
                .set(ChatRecord::getAnswerCount, answerCount)
                .eq(ChatRecord::getId, entity.getId()));
    }

    private String post(String uuid, String url, String requestBody) {

        log.info("[{}]请求 ===> {} \n{}", uuid, url, requestBody);
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        HttpResponse response = null;
        try {
            response = HttpUtil.createPost(url).body(requestBody).timeout(30000).execute();
        } catch (Exception e) {
            log.error("[{}]请求 ===> {}, 失败\n{}", uuid, url, requestBody, e);
        }
        Assert.notNull(response, "请求算法接口失败");

        int responseStatus = response.getStatus();
        String responseBody = response.body();

        stopWatch.stop();
        log.info("[{}]响应 <=== {} [{} - {}s]\n{}", uuid, url, responseStatus, stopWatch.getTotalTimeSeconds(), responseBody);
        Assert.isTrue(HttpStatus.HTTP_OK == responseStatus, "算法接口响应失败");

        Assert.notBlank(responseBody, "算法接口响应内容错误");
        responseBody = lastResponseBody(responseBody); // 去除[SEP]符号
        return responseBody;
    }

    /**
     * 获取最后[SEP]符号内是数据
     * @param responseBody
     * @return
     */
    private String lastResponseBody(String responseBody) {
        if (StringUtils.isNotEmpty(responseBody) && responseBody.contains("[SEP]")) {
            String[] bodys = responseBody.split("\\[SEP\\]");
            responseBody = bodys[bodys.length - 1];
        }
        return responseBody;
    }

    private void chatAnswer(AssistantQuestionRequest questionRequest, String url, String requestMsg, Long chatId, Integer modelType) {
        String uuid = questionRequest.getChatNo();
        String clientId = questionRequest.getClientId();
        log.info("[{}]请求 {} ===> {} \n{}", clientId, uuid, url, requestMsg);
        boolean noSave = questionRequest.isNoSave();
        IService<ChatRecord> _that = baseService;
        // [SEP]{"quote": null, "response": [{"type": "str", "content": "SQL查询语句：\n", "no": 0}, {"type": "code", "content": "", "no": 1}], "nodes": {}, "recommend_questions": [], "summary": null}[SEP]
        String leftBrace = "{";
        String rightBrace = "}";
        String sep = "[SEP]"; // 返回内容分割符 如[SEP]这里是返回内容[SEP]
        String sepEscape = "\\[SEP\\]"; // 分割符正则符号
        String sepHead = sep + leftBrace;
        String sepTail = rightBrace + sep;
        String sepTailEscape = rightBrace + sepEscape;

        AtomicInteger responseNum = new AtomicInteger();
        AtomicBoolean isOnNext = new AtomicBoolean(true);
        StringBuilder responseAll = new StringBuilder(); // 全部响应内容
        StringBuilder responseTmp = new StringBuilder(); // 临时响应内容
        String[] responses = new String[1]; // 单次响应内容

        Flux<DataBuffer> bufferFlux = webClient.post()
                .uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(requestMsg), String.class)
                .retrieve()
                .bodyToFlux(DataBuffer.class)
                .doFinally(event -> {
                    // event.toString()=onComplete
                    // event.toString()=OnError
                    log.info("===问答内容结束" + event.toString() + "===");
                    if (isOnNext.get()) {
                        SseServer.sendMessage(clientId, JSON.toJSONString(R.fail(1, null))); // 1状态码代表回答内容开始
                        isOnNext.set(false);
                    }
                    SseServer.sendMessage(clientId, JSON.toJSONString(R.fail(0, null))); // 0状态码代表回答内容结束
                    if (event.toString().contains("onComplete")) { //
                        if (!noSave) {
                            String answer;
                            if (responseAll.length() > 0) {
                                JSONObject jsonObject = new JSONObject();
                                jsonObject.put("message", responseAll.toString());
                                answer = jsonObject.toJSONString();
                            } else {
                                answer = responses[0];
                            }
                            if (StringUtils.isNotBlank(answer)) {
                                _that.update(Wrappers.<ChatRecord>lambdaUpdate()
                                        .set(ChatRecord::getAnswer, answer)
                                        .eq(ChatRecord::getId, chatId));
                            }
                        }
                    }

                    // 是否开启
                    if (neteaseTextCheckService.isEnabled()) {
                        if (ModelTypeConstant.COMMON.equalsValue(modelType)) {
                            // 会话结束
                            this.neteaseTextCheckService.textCheck(event.toString(), PushedEventEnum.END_SESSION.getCode());
                        }
                    }

                })
                .doOnCancel(() -> {

                })
                .doOnError(e -> {
                    if (isOnNext.get()) {
                        SseServer.sendMessage(clientId, JSON.toJSONString(R.fail(1, null))); // 1状态码代表回答内容开始
                        isOnNext.set(false);
                    }
                    log.error("[{}]请求 {} ===> {}, 失败\n{}", clientId, uuid, url, requestMsg, e);
                    String remark = "请求算法接口失败";
                    if (!noSave) {
                        JSONObject jsonObject = new JSONObject();
                        jsonObject.put("message", remark);
                        baseService.update(Wrappers.<ChatRecord>lambdaUpdate()
                                .set(ChatRecord::getAnswer, jsonObject.toJSONString())
                                .set(ChatRecord::getRemark, remark)
                                .eq(ChatRecord::getId, chatId));
                    }
                    JSONObject jsonResponse = new JSONObject();
                    jsonResponse.put("response", remark);
                    SseServer.sendMessage(clientId, jsonResponse.toJSONString());

                    // 是否开启
                    if (neteaseTextCheckService.isEnabled()) {
                        if (ModelTypeConstant.COMMON.equalsValue(modelType)) {
                            // 会话结束
                            this.neteaseTextCheckService.textCheck(remark, PushedEventEnum.END_SESSION.getCode());
                        }
                    }
                })
                .doOnNext(buffer -> {
                    if (isOnNext.get()) {
                        SseServer.sendMessage(clientId, JSON.toJSONString(R.fail(1, null))); // 1状态码代表回答内容开始
                        isOnNext.set(false);
                    }
                    if (buffer.readableByteCount() > 0) {
                        int index = responseNum.getAndIncrement();
                        byte[] bytes = new byte[buffer.readableByteCount()];
                        buffer.read(bytes);
                        String answerVal = new String(bytes);
                        /*if (index == 0) {
                            log.info("客户端：{}，序号：{}，{}", clientId, index, answer);
                        }*/
                        log.debug("客户端：{}，序号：{}，{}", clientId, index, answerVal);

                        // 如果返回内容包括多个}[SEP][SEP]{这样的符号，需要循环分割处理
                        do {
                            String answerTmp = null;
                            String answer = answerVal;
                            if (answer.contains(sepTail)) { // 只包含}[SEP]结束符号  例如：内容}[SEP]
                                String[] answers = answer.split(sepTailEscape);
                                if (answers.length >= 1) {
                                    if (answers[0].contains(sepHead)) { // 包含[SEP]{开始符号
                                        responseTmp.setLength(0); // 清空临时字符缓存
                                        responseTmp.append(answers[0].replace(sep, "")).append(rightBrace);
                                        answer = responseTmp.toString();
                                        answerTmp = answerVal.substring(answers[0].length() + sepTail.length());
                                    } else {
                                        responseTmp.append(answers[0] + rightBrace);
                                        answer = responseTmp.toString();
                                        if (answer.contains(sep)) {
                                            answer = answer.replace(sep, "");
                                        }
                                        responseTmp.setLength(0); // 清空临时字符缓存
                                        answerTmp = answerVal.substring(answers[0].length() + sepTail.length());
                                    }
                                } else {
                                    responseTmp.append(answer.replace(sep, ""));
                                    answer = responseTmp.toString();
                                    responseTmp.setLength(0); // 清空临时字符缓存
                                }
                            } else if (answer.contains(sepHead)) { // 包含[SEP]{开始符号
                                responseTmp.setLength(0); // 清空临时字符缓存
                                if (answer.contains(sepTail)) { // 包含}[SEP]结束符号  例如：[SEP]{内容}[SEP]
                                    answer = answer.replace(sep, "");
                                } else {
                                    // 不包含}[SEP]结束符号 例如：[SEP]{内容
                                    responseTmp.append(answer.replace(sep, ""));
                                }
                            } else {
                                if (responseTmp.length() > 0) {
                                    try {
                                        JSON.parseObject(responseTmp.toString());
                                        responseTmp.setLength(0); // 清空临时字符缓存
                                    } catch (Exception e) {}
                                    // 不包含开始与结束标识
                                    responseTmp.append(answer); // 继续添加字符
                                    if (responseTmp.toString().contains(sepTail)) { // 处理结束分割符截断问题
                                        // 序号：17，[SEP]{"response": "..."}]}[SE
                                        // 序号：18，P]
                                        answer = responseTmp.toString().replace(sep, "");
                                        responseTmp.setLength(0); // 清空临时字符缓存
                                    }
                                }
                            }

                            try {
                                JSONObject jsonObject = JSON.parseObject(answer);
                                log.info("【jsonObject】 {}", JSON.toJSONString(jsonObject));
                                answer = answer.replace("�", ""); // 替换乱码
                                if (!noSave && jsonObject.containsKey("response")) {
                                    Object respObj = jsonObject.get("response");
                                    if (respObj instanceof String) {
                                        responseAll.append(jsonObject.getString("response"));
                                    } else {
                                        responses[0] = answer;
                                    }
                                }
                                // 是否开启
                                if (neteaseTextCheckService.isEnabled()) {
                                    // 通用大助手 进行文本检测
                                    if (ModelTypeConstant.COMMON.equalsValue(modelType)) {
                                        // 流式输出检测
                                        NeteaseTextCheckResponse textCheckResponse = this.neteaseTextCheckService.textCheck(answer, PushedEventEnum.STREAM_OUTPUT.getCode());
                                        Integer suggestion = Optional.ofNullable(textCheckResponse.getSuggestion()).orElse(null);
                                        boolean suggestPass = SuggestStatusEnum.PASS.getCode().equals(suggestion);
                                        if (Objects.nonNull(suggestion) && !suggestPass) {
                                            JSONObject newAnswer = JSONObject.parseObject(answer);
                                            newAnswer.put("sensitive", "抱歉，作为一个安全的人工智能助手，我无法回答您的问题。");
                                            if (!noSave) {
                                                JSONObject message = new JSONObject();
                                                message.put("message", "抱歉，作为一个安全的人工智能助手，我无法回答您的问题。");
                                                baseService.update(Wrappers.<ChatRecord>lambdaUpdate()
                                                        .set(ChatRecord::getAnswer, JSON.toJSONString(message))
                                                        .eq(ChatRecord::getId, chatId));
                                            }
                                            SseServer.sendMessage(clientId, JSON.toJSONString(newAnswer));
                                            Assert.isTrue(false, "出现了敏感信息");
                                        }
                                    }
                                }
                                SseServer.sendMessage(clientId, answer);
                            } catch (Exception e) {
                                log.info(e.getMessage());
                                if (e instanceof IllegalArgumentException) {
                                    throw e;
                                }
                            }
                            if (StringUtils.isEmpty(answerTmp)) {
                                break;
                            }
                            answerVal = answerTmp;
                        } while (true);
                    }
                });
        // 通过订阅，消费DataBuffer数据
        bufferFlux.subscribe(DataBufferUtils::release);
    }

    /**
     * 文本检测统一处理
     *
     * @param content
     * @return
     */
    private ChatQuestionResponse neteaseTextCheck(String content, int chatStatusCode, boolean noSave, ChatRecord entity) {
        // 是否开启问题检测
        if (!neteaseTextCheckService.isEnabled()) {
            return null;
        }
        // 调用文本检测接口
        NeteaseTextCheckResponse textCheckResponse = this.neteaseTextCheckService.textCheck(content, PushedEventEnum.INPUT_CHECK.getCode());
        Integer suggestion = Optional.ofNullable(textCheckResponse.getSuggestion()).orElse(null);
        boolean suggestPass = SuggestStatusEnum.PASS.getCode().equals(suggestion);
        if (Objects.isNull(suggestion) || suggestPass) {
            return null;
        }
        ChatQuestionResponse response = new ChatQuestionResponse();
        response.setDataId(entity.getId());
        response.setChatNo(noSave ? null : entity.getChatNo());
        if (chatStatusCode == ChatStatusEnum.QUESTION.getCode()) {
            response.setSensitive("输入内容不符合安全规则，已被拦截。");
        } else if (chatStatusCode == ChatStatusEnum.ANSWER.getCode()) {
            response.setSensitive("抱歉，作为一个安全的人工智能助手，我无法回答您的问题。");
        }
        return response;
    }

    /**
     * 根据历史对话
     * @param modelType 助手类型
     * @param chatNo 流水号
     * @param limitCount 记录数量
     */
    private List<List<String>> getHistory(Integer modelType, String chatNo, Integer limitCount){
        List<List<String>> history = Lists.newArrayList();

        List<ChatRecord> list = baseService.list(Wrappers.<ChatRecord>lambdaQuery()
                .eq(ChatRecord::getChatNo, chatNo)
                .orderByDesc(ChatRecord::getCreateTime)
                .last("LIMIT " + limitCount)
        );

        if (CollUtil.isEmpty(list)) {
            return history;
        }

        list.sort(Comparator.comparing(ChatRecord::getCreateTime));

        if (ModelTypeConstant.COMMON.equalsValue(modelType)) {
            history = list.stream().map(a -> {
                String dbQuestion = a.getQuestion();
                String dbAnswer = "";
                String responseBody = a.getAnswer();
                if (StringUtils.isNotBlank(responseBody)) {
                    JSONObject jsonObject = JSON.parseObject(lastResponseBody(responseBody));
                    dbAnswer = Optional.ofNullable(jsonObject.getString("message")).orElse("");
                }
                return Lists.newArrayList(dbQuestion, dbAnswer);
            }).collect(Collectors.toList());
            // 去掉空回答问题
            history = history.stream()
                    .filter(answers -> CollUtil.isNotEmpty(answers) && StringUtils.isNotBlank(answers.get(1)))
                    .collect(Collectors.toList());

        } else if (ModelTypeConstant.LEGAL.equalsValue(modelType)
                || ModelTypeConstant.THINK.equalsValue(modelType)
        ) {
            history = list.stream().map(a -> {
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
            history = history.stream()
                    .filter(answers -> CollUtil.isNotEmpty(answers) && StringUtils.isNotBlank(answers.get(1)))
                    .collect(Collectors.toList());

        } else if (ModelTypeConstant.GI.equalsValue(modelType)) {
            history = list.stream().map(a -> {
                String responseBody = a.getAnswer();
                List<String> massageList = Lists.newArrayList();
                if (StringUtils.isNotBlank(responseBody)) {
                    /*String sep = "[SEP]";
                    if (responseBody.contains(sep)) {
                        responseBody = responseBody.replace(sep, "");
                    }*/
                    JSONObject jsonObject = JSON.parseObject(lastResponseBody(responseBody));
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
                return massageList;
            }).collect(Collectors.toList());
            // 去掉空回答问题
            history = history.stream().filter(CollUtil::isNotEmpty).collect(Collectors.toList());
        }

        return history;
    }
}
