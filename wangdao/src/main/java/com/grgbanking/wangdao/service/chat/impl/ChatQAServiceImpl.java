package com.grgbanking.wangdao.service.chat.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.IService;
import com.google.common.collect.Lists;
import com.grgbanking.wangdao.base.config.WebSearchProperties;
import com.grgbanking.wangdao.base.constant.*;
import com.grgbanking.wangdao.base.security.AuthenticationContextHolder;
import com.grgbanking.wangdao.domain.model.ChatAssistant;
import com.grgbanking.wangdao.domain.model.ChatBot;
import com.grgbanking.wangdao.domain.model.ChatRecord;
import com.grgbanking.wangdao.domain.param.chat.*;
import com.grgbanking.wangdao.domain.param.file.FileDataDTO;
import com.grgbanking.wangdao.domain.param.magileai.ApiKeywordRequest;
import com.grgbanking.wangdao.domain.param.textcheck.NeteaseTextCheckResponse;
import com.grgbanking.wangdao.domain.param.write.parser.FileParserResultDTO;
import com.grgbanking.wangdao.mapper.ChatAssistantMapper;
import com.grgbanking.wangdao.mapper.ChatBotMapper;
import com.grgbanking.wangdao.service.builder.IChatRequestBuilder;
import com.grgbanking.wangdao.service.chat.IChatQAService;
import com.grgbanking.wangdao.service.chat.IChatRecordService;
import com.grgbanking.wangdao.service.chat.INeteaseTextCheckService;
import com.grgbanking.wangdao.service.system.ISysFileInfoService;
import com.grgbanking.wangdao.service.system.ISysFileParserService;
import com.grgbanking.wangdao.utils.HttpSendMessageUtils;
import com.grgbanking.wangdao.utils.HttpUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import javax.annotation.PostConstruct;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatQAServiceImpl implements IChatQAService {

    private final ChatAssistantMapper chatModelMapper;
    private final ChatBotMapper chatBotMapper;
    private final IChatRecordService baseService;
    private final INeteaseTextCheckService neteaseTextCheckService;
    private final ISysFileInfoService fileInfoService;
    private final ISysFileParserService fileParserService;
    private final WebSearchProperties webSearchProperties;

    private final WebClient.Builder webClientBuilder;
    // 用于存储flux订阅队列
    private final ConcurrentHashMap<Long, Disposable> fluxMap = new ConcurrentHashMap<>();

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
    public ChatQuestionResponse httpForApp(ChatQuestionRequest request) {
        Boolean firstQuestion = null;
        Long modelId = request.getModelId();
        String chatNo = request.getChatNo();
        String question = request.getQuestion();
        Long editId = request.getEditId();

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
        entity.setType(ChatRecordTypeConstant.MODEL.getValue());
        entity.setId(editId);

        if (!request.isNoSave()) {
            boolean save = baseService.saveOrUpdate(entity);
            Assert.isTrue(save, "提问失败");
        }

        Integer modelType = chatModel.getModelType();
        String questionUrl = chatModel.getQuestionUrl();
        Assert.notBlank(questionUrl, "助手未配置问题接口");

        request.setModelType(modelType);

        if (chatModel.isTextCheckFlag()) {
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
        }

        ModelTypeConstant modelTypeConstant = ModelTypeConstant.valueOf(modelType);

        IChatRequestBuilder requestBuilder = modelTypeConstant.getRequestBuilder();
        questionUrl = requestBuilder.getQuestionUrl(request, chatModel);

        // 获取请求参数内容
        ChatRequestBuildParam buildParam = new ChatRequestBuildParam();
        buildParam.setModelCode(chatModel.getModelCode());
        String requestBody = requestBuilder.buildRequest(request, baseService, buildParam);
        Assert.notBlank(requestBody, "参数错误");

        String responseBody = null;

        String remark = null;
        try {
            responseBody = HttpUtils.sendPost(chatNo, questionUrl, requestBody);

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

    @Override
    public void streamForAssistant(ChatQuestionRequest request, HttpServletResponse response) throws InterruptedException {
        Boolean firstQuestion = null;
        Long modelId = request.getModelId();
        String chatNo = request.getChatNo();
        String question = request.getQuestion();
        Long editId = request.getEditId();
        boolean noSave = request.isNoSave();

        if (StringUtils.isBlank(chatNo)) {
            firstQuestion = Boolean.TRUE;
            chatNo = this.getChatNo();
        }

        ChatAssistant chatModel = chatModelMapper.selectById(modelId);
        Assert.notNull(chatModel, "助手错误");
        Integer streamType = chatModel.getStreamType();
        Integer modelType = chatModel.getModelType();
        String questionUrl = chatModel.getQuestionUrl();

        ModelTypeConstant modelTypeConstant = ModelTypeConstant.valueOf(modelType);
        Assert.isFalse(streamType.equals(0), "助手推流方式错误，请联系管理员");
        Assert.notBlank(questionUrl, "助手未配置问题接口");
        Assert.notNull(modelTypeConstant, "助手类型配置错误：{}", modelType);

        Long userId = AuthenticationContextHolder.getUserId();
        boolean checkTextFlag = false;

        ChatRecord entity = new ChatRecord();
        entity.setChatNo(chatNo);
        entity.setModelId(modelId);
        entity.setQuestion(question);
        entity.setFirst(firstQuestion);
        entity.setUserId(userId);
        entity.setType(ChatRecordTypeConstant.MODEL.getValue());
        entity.setId(editId);

        if (ModelTypeConstant.THINK.equalsValue(modelType)){
            if (StrUtil.isBlank(question)) {
                entity.setQuestion("-");
            }
        } else {
            Assert.notBlank(question, "请输入问题");
        }

        if (!noSave) {
            boolean save = baseService.saveOrUpdate(entity);
            Assert.isTrue(save, "提问失败");
        }

        Map<String, Object> params = new LinkedHashMap<>();
        params.put("dataId", entity.getId());
        params.put("chatNo", noSave ? null : chatNo);

        request.setModelType(modelType);
        try {
            HttpSendMessageUtils.sendMessageHttpStart(response, params);// 1状态码代表回答内容开始
            log.info("[流式问答] chatId:{} start", entity.getId());
        } catch (IOException ex) {
            log.error("sendMessageHttp发送消息异常", ex);
            throw new RuntimeException(ex);
        }

        if (chatModel.isTextCheckFlag()) {
            // 是否开启问题检测
            boolean checkResult = this.questionCheck(question, noSave, entity, response);
            if (checkResult) {
                return;
            }
        }

        IChatRequestBuilder requestBuilder = modelTypeConstant.getRequestBuilder();
        questionUrl = requestBuilder.getQuestionUrl(request, chatModel);

        // 拼装请求参数
        ChatRequestBuildParam buildParam = new ChatRequestBuildParam();
        buildParam.setRequestId(entity.getId().toString());
        buildParam.setModelCode(chatModel.getModelCode());

        if (ModelTypeConstant.THINK.equalsValue(modelType)) {
            BotPromptDTO promptData = this.dealStream(request, entity, response);

            buildParam.setWebContent(promptData.getWebContent());
            buildParam.setFileContent(promptData.getFileContent());
        }

        String requestBody = requestBuilder.buildRequest(request, baseService, buildParam);
        Assert.notBlank(requestBody, "参数错误");

        // 请求数据
        this.chatAnswer(noSave, questionUrl, requestBody, entity.getId(), checkTextFlag, response);

        // 添加刷新逻辑
        if (Objects.nonNull(request.getHiddenId())) {
            this.refreshShowAnswerCount(entity, request.getHiddenId());
        }

        try {
            HttpSendMessageUtils.sendMessageHttpEnd(response, params);
            fluxMap.remove(entity.getId());//移除订阅队列
            log.info("[流式问答] chatId:{} end", entity.getId());
        } catch (IOException e) {
            log.error("sendMessageHttpBlocking发送消息异常", e);
            throw new RuntimeException(e);
        }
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
        String department = request.getDepartment();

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
        apiRequest.setModel_code(chatModel.getModelCode());
        if (StringUtils.isNotBlank(reqType)) {
            if (Constants.STR_ONE.equals(reqType)) {
                apiRequest.setType("data");
            } else {//默认问知识
                apiRequest.setType("policy");
            }
        }
        if (ModelTypeConstant.COMMON.equalsValue(modelType)) {
            apiRequest.setDepartment(department);
        }

        String requestBody = JSONUtil.toJsonStr(apiRequest);

        String uuid = UUID.randomUUID().toString(true);
        String responseBody = null;
        try {
            responseBody = HttpUtils.sendPost(uuid, keywordUrl, requestBody);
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

    private void chatAnswer(boolean noSave, String url, String requestMsg, Long chatId, boolean checkTextFlag, HttpServletResponse response) throws InterruptedException {

        log.info("[流式问答] chatId:{} 请求 ===> {} \n{}", chatId, url, requestMsg);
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
        CountDownLatch latch = new CountDownLatch(1);
        Flux<DataBuffer> bufferFlux = webClient.post()
                .uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(requestMsg), String.class)
                .retrieve()
                .bodyToFlux(DataBuffer.class)
                .doFinally(event -> {
                    try {
                        log.info("[流式问答] chatId:{} ===问答内容结束" + event.toString() + "===", chatId);
                        if (isOnNext.get()) {
                            isOnNext.set(false);
                        }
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
                        if (neteaseTextCheckService.isEnabled() && checkTextFlag) {
                            // 会话结束
                            this.neteaseTextCheckService.textCheck(event.toString(), PushedEventEnum.END_SESSION.getCode());
                        }
                    } catch (Exception e) {
                        log.error("sendMessageHttp发送消息异常", e);
                        throw new RuntimeException(e);
                    } finally {
                        latch.countDown();
                    }
                })
                .doOnCancel(() -> {
                    try {
                        log.info("[流式问答] chatId:{} ===问答内容取消===", chatId);
                        if (isOnNext.get()) {
                            isOnNext.set(false);
                        }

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

                        // 是否开启
                        if (neteaseTextCheckService.isEnabled() && checkTextFlag) {
                            // 会话结束
                            this.neteaseTextCheckService.textCheck("onCancel", PushedEventEnum.END_SESSION.getCode());
                        }
                    } catch (Exception e) {
                        log.error("sendMessageHttp发送消息异常", e);
                        throw new RuntimeException(e);
                    } finally {
                        latch.countDown();
                    }
                })
                .doOnError(e -> {
                    if (isOnNext.get()) {
                        isOnNext.set(false);
                    }
                    log.error("[流式问答] chatId: {} 请求 ===> {}, 失败\n{}", chatId, url, requestMsg, e);
                    String remark = "问答服务业务繁忙，请稍后再试";
                    if (!noSave) {
                        JSONObject jsonObject = new JSONObject();
                        jsonObject.put("message", remark);
                        baseService.update(Wrappers.<ChatRecord>lambdaUpdate()
                                .set(ChatRecord::getAnswer, jsonObject.toJSONString())
                                .set(ChatRecord::getRemark, remark)
                                .eq(ChatRecord::getId, chatId));
                    }

                    try {
                        HttpSendMessageUtils.sendMessageHttpError(response, remark);
                    } catch (IOException ex) {
                        log.error("sendMessageHttp发送消息异常", ex);
                        throw new RuntimeException(ex);
                    }

                    // 是否开启
                    if (neteaseTextCheckService.isEnabled() && checkTextFlag) {
                        // 会话结束
                        this.neteaseTextCheckService.textCheck(remark, PushedEventEnum.END_SESSION.getCode());
                    }
                })
                .doOnNext(buffer -> {
                    if (isOnNext.get()) {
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
                        log.debug("[流式问答] chatId:{} 序号：{}，{}", chatId, index, answerVal);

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
                                    } catch (Exception e) {
                                    }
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
                                log.info("[流式问答] chatId:{}，【jsonObject】 {}", chatId, JSON.toJSONString(jsonObject));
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
                                if (checkTextFlag && neteaseTextCheckService.isEnabled()) {
                                    // 进行文本检测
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
                                        try {
                                            HttpSendMessageUtils.sendMessageHttp(JSON.toJSONString(newAnswer), response);
                                        } catch (IOException ex) {
                                            log.error("sendMessageHttp发送消息异常", ex);
                                            throw new RuntimeException(ex);
                                        }
                                        Assert.isTrue(false, "出现了敏感信息");
                                    }
                                }
                                try {
                                    HttpSendMessageUtils.sendMessageHttp(answer, response);
                                } catch (IOException ex) {
                                    log.error("sendMessageHttp发送消息异常", ex);
                                    throw new RuntimeException(ex);
                                }
                            } catch (Exception e) {
                                log.error("[流式问答] chatId:{} answer:{} error: {}", chatId, answer, e.getMessage());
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
        Disposable subscribe = bufferFlux.subscribe(DataBufferUtils::release);

        // 加入队列
        fluxMap.put(chatId, subscribe);

        // 同步等待： 因异步会关闭HttpEventStream的流
        latch.await();

        log.info("[流式问答] chatId:{} chatAnswer 结束", chatId);
    }

    @Override
    public void streamStop(Long chatId){
        Disposable subscribe = fluxMap.get(chatId);
        if (Objects.isNull(subscribe)) {
            return;
        }

        try {
            subscribe.dispose();
            log.error("[流式终止] info:{}", chatId);
        } catch (Exception e) {
            log.error("[流式终止] chatId:{} error: {}", chatId, e.getMessage());
        }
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

    private boolean questionCheck(String question, boolean noSave, ChatRecord entity, HttpServletResponse response){
        ChatQuestionResponse chatQuestionResponse = this.neteaseTextCheck(question, ChatStatusEnum.QUESTION.getCode(), noSave, entity);
        boolean result = false;
        if (Objects.nonNull(chatQuestionResponse)) {
            if (!noSave) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("message", chatQuestionResponse.getSensitive());
                baseService.update(Wrappers.<ChatRecord>lambdaUpdate()
                        .set(ChatRecord::getAnswer, JSON.toJSONString(jsonObject))
                        .eq(ChatRecord::getId, entity.getId()));
            }
            try {
                HttpSendMessageUtils.sendMessageHttp(JSON.toJSONString(chatQuestionResponse), response);
            } catch (IOException e) {
                log.error("sendMessageHttp发送消息异常", e);
                throw new RuntimeException(e);
            }

            result = true;
        }

        return result;
    }

    /*********************************************模型相关*************************************************/

    private BotPromptDTO dealStream(ChatQuestionRequest request, ChatRecord entity, HttpServletResponse response){

        String question = request.getQuestion();
        boolean noSave = request.isNoSave();
        boolean webSearchFlag = request.isWebSearchFlag();
        Set<Long> fileIds = request.getFileIds();

        JSONArray webContent = new JSONArray();
        boolean fileUploadFlag = false;
        String fileInfo = null;
        JSONArray fileContent = new JSONArray();
        List<FileDataDTO> fileDataList = Lists.newArrayList();

        // 推送网页内容
        if (webSearchFlag) {
            Assert.notBlank(question, "联网搜索需输入问题");

            webContent = webSearchProperties.webSearch(question);
            if (Objects.nonNull(webContent)) {
                //清除siteName字段，不推送到前端
                JSONArray viewContent = webContent.stream().map(item -> {
                    JSONObject obj = ((JSONObject) item).clone();
                    obj.remove("siteName");
                    return obj;
                }).collect(JSONArray::new, JSONArray::add, JSONArray::addAll);

                try {
                    JSONObject webObject = new JSONObject();
                    webObject.put("viewType", 1);
                    webObject.put("webContent", viewContent);
                    HttpSendMessageUtils.sendMessageHttp(webObject.toString(), response);
                } catch (IOException ex) {
                    log.error("sendMessageHttp发送消息异常", ex);
                    throw new RuntimeException(ex);
                }
            }
        } else if (CollectionUtils.isNotEmpty(fileIds)) {

            for (Long fileId : fileIds) {
                FileDataDTO fileData = fileInfoService.getDataById(fileId);
                if (Objects.isNull(fileData)) {
                    continue;
                }


                FileParserResultDTO fileCache = fileParserService.getResultByFileId(fileId);;
                if (Objects.isNull(fileCache) || StrUtil.isBlank(fileCache.getMd_content())) {
                    continue;
                }
                JSONObject fileObject = new JSONObject();
                fileObject.put("FileName", fileData.getOriginalName());
                fileObject.put("md_content", fileCache.getMd_content());
                fileContent.add(fileObject);
                fileDataList.add(fileData);
            }

            fileUploadFlag = true;
            fileInfo = JSON.toJSONString(fileDataList);
        }

        BotPromptDTO promptData = new BotPromptDTO();
        promptData.setWebContent(webContent);
        promptData.setFileContent(fileContent);
        promptData.setFileDataList(fileDataList);

        entity.setDeepSearchFlag(request.isDeepThinkFlag());
        entity.setWebSearchFlag(webSearchFlag);
        entity.setWebContent(webContent.toString());
        entity.setFileUploadFlag(fileUploadFlag);
        entity.setFileContent(fileContent.toString());
        entity.setFileInfo(fileInfo);

        if (!noSave) {
            boolean save = baseService.updateById(entity);
            Assert.isTrue(save, "提问失败");
        }

        return promptData;
    }

    @Override
    public void streamForBot(ChatQuestionRequest request, HttpServletResponse response) throws InterruptedException {
        Boolean firstQuestion = null;
        Long botId = request.getBotId();
        String chatNo = request.getChatNo();
        String question = request.getQuestion();
        boolean noSave = request.isNoSave();
        Long editId = request.getEditId();

        if (StringUtils.isBlank(chatNo)) {
            firstQuestion = Boolean.TRUE;
            chatNo = this.getChatNo();
        }

        ChatBot chatBot = chatBotMapper.selectById(botId);
        Assert.notNull(chatBot, "模型错误");

        Long userId = AuthenticationContextHolder.getUserId();

        ChatRecord entity = new ChatRecord();
        entity.setChatNo(chatNo);
        entity.setModelId(botId);
        entity.setQuestion(question);
        entity.setFirst(firstQuestion);
        entity.setUserId(userId);
        entity.setType(ChatRecordTypeConstant.BOT.getValue());
        entity.setId(editId);

        if (!noSave) {
            if (StrUtil.isBlank(question)) {
                entity.setQuestion("-");
            }
            boolean save = baseService.saveOrUpdate(entity);
            Assert.isTrue(save, "提问失败");
        }

        Long chatId = entity.getId();
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("dataId", chatId);
        params.put("chatNo", noSave ? null : chatNo);

        try {
            HttpSendMessageUtils.sendMessageHttpStart(response, params);// 1状态码代表回答内容开始
            log.info("[流式问答] chatId:{} bot start", chatId);
        } catch (IOException ex) {
            log.error("sendMessageHttp发送消息异常", ex);
            throw new RuntimeException(ex);
        }

        // 是否开启问题检测
        if (StringUtils.isNotBlank(question) && chatBot.isTextCheckFlag()) {
            boolean result = this.questionCheck(question, noSave, entity, response);
            if (result) {
                return;
            }
        }

        BotPromptDTO promptData = this.dealStream(request, entity, response);
  ;
        // 拼装请求参数
        ChatRequestBuildParam buildParam = new ChatRequestBuildParam();
        buildParam.setModelCode(chatBot.getModelCode());
        buildParam.setWebContent(promptData.getWebContent());
        buildParam.setFileContent(promptData.getFileContent());

        String requestBody = ModelTypeConstant.THINK.getRequestBuilder().buildRequest(request, baseService, buildParam);
        Assert.notBlank(requestBody, "参数错误");

        String questionUrl = chatBot.getQuestionUrl();
        if (request.isDeepThinkFlag()) {
            questionUrl = chatBot.getDeepThinkUrl();
        }

        // 请求数据
        this.chatAnswer(noSave, questionUrl, requestBody, chatId, chatBot.isTextCheckFlag(), response);

        try {
            HttpSendMessageUtils.sendMessageHttpEnd(response, params);
            fluxMap.remove(chatId);//移除订阅队列
            log.info("[流式问答] chatId:{} bot end", chatId);
        } catch (IOException e) {
            log.error("sendMessageHttpBlocking发送消息异常", e);
            throw new RuntimeException(e);
        }
    }
}
