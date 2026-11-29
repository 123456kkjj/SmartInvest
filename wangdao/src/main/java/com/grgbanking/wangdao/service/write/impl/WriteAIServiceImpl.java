package com.grgbanking.wangdao.service.write.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.StopWatch;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpStatus;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.google.common.collect.Maps;
import com.grgbanking.wangdao.base.constant.SysConfigEnum;
import com.grgbanking.wangdao.domain.model.*;
import com.grgbanking.wangdao.domain.param.enums.DocTypeEnum;
import com.grgbanking.wangdao.domain.param.write.ai.*;
import com.grgbanking.wangdao.domain.param.write.doc.WriteDocSaveReq;
import com.grgbanking.wangdao.domain.param.write.parser.FileParserResultDTO;
import com.grgbanking.wangdao.domain.param.write.proofread.WriteProofreadAIReq;
import com.grgbanking.wangdao.domain.param.write.proofread.WriteProofreadAIResp;
import com.grgbanking.wangdao.domain.param.write.proofread.WriteProofreadElementData;
import com.grgbanking.wangdao.domain.param.write.template.WriteTemplateWatchAIData;
import com.grgbanking.wangdao.domain.param.write.template.WriteTemplateWatchAIReq;
import com.grgbanking.wangdao.domain.param.write.template.WriteTemplateWatchAIResp;
import com.grgbanking.wangdao.domain.param.write.template.WriteTemplateWatchWebReq;
import com.grgbanking.wangdao.mapper.SysConfigMapper;
import com.grgbanking.wangdao.mapper.WriteTemplateMapper;
import com.grgbanking.wangdao.service.system.ISysFileParserService;
import com.grgbanking.wangdao.service.write.*;
import com.grgbanking.wangdao.utils.RedisCache;
import com.grgbanking.wangdao.utils.WriteStreamUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.google.common.collect.Lists;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WriteAIServiceImpl implements IWriteAIService {

    private final SysConfigMapper sysConfigMapper;

    private final IWriteDocService docService;

    private final RedisCache redisCache;

    private final ISysFileParserService fileParserService;

    private final IWriteChatService chatService;

    private final IWriteMaterialService materialService;

    private final IWriteArticleService articleService;

    private final WriteTemplateMapper writeTemplateMapper;

    // 流式客户端
    private WebClient webClient;
    @Resource
    private WebClient.Builder webClientBuilder;
    @PostConstruct
    private void init() {
        this.webClient = webClientBuilder.build();
    }

    // 用于存储flux订阅队列
    private final Map<String, WriteStreamSubscription> activeSubscriptions = new ConcurrentHashMap<>();

    /**
     * 摘要生成
     */
    @Override
    public WriteSummaryWebResp summary(WriteSummaryWebReq req) {

        String apiUrl = sysConfigMapper.getValueByCode(SysConfigEnum.AI_WRITE_SUMMARY_URL.getCode());

        // 保存文档记录
        WriteDoc writeDoc = docService.saveFirst(req);

        WriteSummaryAIReq aiReq = new WriteSummaryAIReq();
        aiReq.setTitle(req.getTitle());
        aiReq.setKeywords(req.getKeywords());
        aiReq.setScene(req.getScene());
        aiReq.setReason(req.getReason());
        aiReq.setMain_content(req.getMatter());
        aiReq.setRemark(req.getRemark());

        String requestBody = JSONUtil.toJsonStr(aiReq);

        String responseContent = null;

        try {
            String requestId = UUID.randomUUID().toString();
            String responseBody = this.post(requestId, apiUrl, requestBody);
            JSONObject responseObj = JSON.parseObject(responseBody);
            responseContent = responseObj.getString("response");
        } catch (Exception e) {
            log.info("[公文写作 - 摘要生成] 算法接口请求失败：{}", e.getMessage());
        }

        WriteSummaryWebResp response = new WriteSummaryWebResp();
        response.setDocId(writeDoc.getId());
        response.setContent(responseContent);
        return response;
    }


    /**
     * 大纲生成
     */
    @Override
    public WriteOutlineWebResp outlineGenerate(WriteOutlineWebReq req) {

        String apiUrl = sysConfigMapper.getValueByCode(SysConfigEnum.AI_WRITE_OUTLINE_URL.getCode());

        // 保存摘要
        WriteDoc writeDoc = docService.saveSummary(req.getDocId(), req.getSummary());

        String template = null;
        if (Objects.nonNull(writeDoc.getTemplateId())) {
            WriteTemplate writeTemplate = writeTemplateMapper.selectById(writeDoc.getTemplateId());
            if (Objects.nonNull(writeTemplate)) {
                template = writeTemplate.getTemplateContent();
            }
        }
        List<String> keywords = Lists.newArrayList();
        if (StringUtils.isNotBlank(writeDoc.getKeywords())) {
            keywords.addAll(Arrays.asList(writeDoc.getKeywords().split(",")));
        }

        WriteOutlineAIReq aiReq = new WriteOutlineAIReq();
        aiReq.setTitle(writeDoc.getTitle());
        aiReq.setScene(writeDoc.getScene());
        aiReq.setKeywords(keywords);
        aiReq.setSummary(writeDoc.getSummary());
        aiReq.setReason(writeDoc.getReason());
        aiReq.setMain_content(writeDoc.getMatter());
        aiReq.setRemark(writeDoc.getRemark());
        aiReq.setTemplate(template);

        String requestBody = JSONUtil.toJsonStr(aiReq);
        JSONArray responseContent = null;

        try {
            String requestId = UUID.randomUUID().toString();
            String responseBody = this.post(requestId, apiUrl, requestBody);
            JSONObject responseObj = JSON.parseObject(responseBody);
            responseContent = responseObj.getJSONArray("response");
        } catch (Exception e) {
            log.info("[关键词] 算法接口请求失败：{}", e.getMessage());
        }

        WriteOutlineWebResp response = new WriteOutlineWebResp();
        response.setDocId(writeDoc.getId());
        response.setResponse(responseContent);
        return response;
    }

    public Boolean outlineSave(WriteOutlineSaveReq req) {

        String outline = null;
        if (Objects.nonNull(req.getOutline())) {
            outline = req.getOutline().toString();
        }

        docService.saveOutline(req.getDocId(), outline);
        return Boolean.TRUE;
    }

    /**
     * 文章生成
     */
    @Override
    public Flux<ServerSentEvent<String>> article(WriteArticleWebReq req){

        String writeId = UUID.randomUUID().toString();
        Long docId = req.getDocId();

        WriteStreamData data = new WriteStreamData(writeId, docId);

        // 流式问答
        String apiUrl = sysConfigMapper.getValueByCode(SysConfigEnum.AI_WRITE_ARTICLE_URL.getCode());

        WriteArticleAIReq aiReq = this.buildArticleAIReq(req);
        String requestBody = JSONUtil.toJsonStr(aiReq);

        //发起会话请求
        return streamChatResponse(apiUrl, requestBody, data);
    }

    /**
     * 文章润色
     * @param request  参数
     */
//    @Override
//    public Flux<ServerSentEvent<String>> modify(WriteModifyRequest request) {
//
//        String apiUrl = sysConfigMapper.getValueByCode(SysConfigEnum.AI_WRITE_MODIFY_URL.getCode());
//        String requestBody = JSONUtil.toJsonStr(request);
//
//        String writeId = UUID.randomUUID().toString();
//
//        WriteStreamData data = new WriteStreamData(writeId);
//        return this.streamChatResponse(apiUrl, requestBody, data);
//    }
    public Flux<ServerSentEvent<String>> modify(WriteModifyRequest request) {

        // 配置值格式：Dify接口地址|API密钥
        String configValue = sysConfigMapper.getValueByCode(SysConfigEnum.AI_WRITE_MODIFY_URL.getCode());
        Assert.notBlank(configValue, "文章润色接口未配置");
        String[] configParts = configValue.split("\\|");
        String apiUrl = configParts[0];
        String apiKey = configParts.length > 1 ? configParts[1] : "";

        String writeId = UUID.randomUUID().toString();
        WriteStreamData data = new WriteStreamData(writeId);

        // 组装 Dify chat-messages 流式请求体（inputs 变量名需与 Dify 应用中定义的一致）
        JSONObject inputs = new JSONObject();
        inputs.put("text", StrUtil.nullToEmpty(request.getText()));
        inputs.put("pre_text", StrUtil.nullToEmpty(request.getPre_text()));
        inputs.put("next_text", StrUtil.nullToEmpty(request.getNext_text()));
        inputs.put("type", StrUtil.nullToEmpty(request.getType()));
        inputs.put("add_on", Objects.isNull(request.getAdd_on()) ? "" : String.valueOf(request.getAdd_on()));

        JSONObject difyReq = new JSONObject();
        difyReq.put("inputs", inputs);
        difyReq.put("response_mode", "streaming");
        difyReq.put("user", writeId);

        return this.streamDifyResponse(apiUrl, apiKey, difyReq.toJSONString(), data);
    }

    /**
     * Dify 流式调用：带 Bearer 鉴权，解析 Dify SSE 事件，
     * 对外仍保持 start/message/end 事件格式（message 数据为 {"content":"..."}）
     */
    private Flux<ServerSentEvent<String>> streamDifyResponse(String url, String apiKey, String requestBody, WriteStreamData extData) {

        final StringBuffer answer = new StringBuffer();
        final String writeId = extData.getWriteId();

        log.info("[AI写作-Dify] {} ===> {} \n{}", writeId, url, requestBody);

        Sinks.Many<ServerSentEvent<String>> mainEventSink = Sinks.many().unicast().onBackpressureBuffer();

        // 1. 先发送开始事件
        mainEventSink.tryEmitNext(WriteStreamUtils.createStartEvent(extData, writeId));

        // 2. 请求 Dify 流式接口
        Disposable disposable = webClient.post()
                .uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + apiKey)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToFlux(String.class)
                .filter(WriteStreamUtils::isValidData)
                .<ServerSentEvent<String>>handle((d, sink) -> {
                    ServerSentEvent<String> event = this.parseDifyEvent(d, writeId, answer);
                    if (Objects.nonNull(event)) {
                        sink.next(event);
                    }
                })
                .subscribe(
                        event -> mainEventSink.tryEmitNext(event),
                        error -> {
                            log.error("[AI写作-Dify] writeId={} 流式调用异常", writeId, error);
                            mainEventSink.tryEmitNext(WriteStreamUtils.createErrorEvent(error, extData, writeId));
                            mainEventSink.tryEmitComplete();
                        },
                        () -> {
                            mainEventSink.tryEmitNext(WriteStreamUtils.createEndEvent(extData, writeId));
                            mainEventSink.tryEmitComplete();
                        }
                );

        // 3. 注册订阅，保证 /write/ai/stop/{writeId} 与定时清理仍然生效
        WriteStreamSubscription subscription = new WriteStreamSubscription(disposable, mainEventSink);
        activeSubscriptions.put(writeId, subscription);

        // 4. 超时与取消处理与原有基础设施保持一致
        return mainEventSink.asFlux()
                .timeout(Duration.ofMinutes(10))
                .onErrorResume(e -> {
                    mainEventSink.tryEmitNext(WriteStreamUtils.createErrorEvent(e, extData, writeId));
                    mainEventSink.tryEmitComplete();
                    return Flux.empty();
                })
                .doOnCancel(() -> {
                    if (!subscription.isCancelled()) {
                        mainEventSink.tryEmitNext(WriteStreamUtils.createEndEvent(extData, writeId));
                        mainEventSink.tryEmitComplete();
                        subscription.cancel();
                    }
                    activeSubscriptions.remove(writeId);
                });
    }

    /**
     * 解析 Dify SSE 事件，转换为原有前端约定的 {"content":"..."} 格式
     */
    private ServerSentEvent<String> parseDifyEvent(String data, String writeId, StringBuffer answer) {
        JSONObject json;
        try {
            json = JSON.parseObject(data);
        } catch (Exception e) {
            log.error("[AI写作-Dify] writeId={}, data={} 转换json失败", writeId, data);
            return null;
        }
        if (Objects.isNull(json)) {
            return null;
        }

        String event = json.getString("event");

        // 工作流：文本增量在 text_chunk 事件的 data.text 中
        if ("text_chunk".equals(event)) {
            JSONObject eventData = json.getJSONObject("data");
            String content = Objects.nonNull(eventData) ? eventData.getString("text") : null;
            if (StrUtil.isNotBlank(content)) {
                answer.append(content);
            }
            JSONObject delta = new JSONObject();
            delta.put("content", StrUtil.nullToEmpty(content));
            return WriteStreamUtils.createEvent("message", delta.toString(), writeId);
        }

        // 工作流执行失败
        if ("workflow_finished".equals(event)) {
            JSONObject eventData = json.getJSONObject("data");
            if (Objects.nonNull(eventData) && "failed".equals(eventData.getString("status"))) {
                throw new RuntimeException("Dify workflow failed: " + eventData.getString("error"));
            }
            return null;
        }

        if ("error".equals(event)) {
            throw new RuntimeException("Dify error: " + json.getString("message"));
        }

        // workflow_started / node_started / node_finished / ping 等事件忽略
        return null;
    }

    public Flux<ServerSentEvent<String>> aiChat(WriteChatReq req) {

        //String writeId = req.getWriteId();
        String writeId = chatService.getChatIdByDocId(req.getDocId());
        Long docId = req.getDocId();
        String question = req.getQuestion();
        List<String> reference = req.getReference();
        String redisKeyPrefix = "write-chat-history-";

        JSONArray history = new JSONArray();

        String redisKey;
        if (StrUtil.isBlank(writeId)) {
            writeId = UUID.randomUUID().toString();

            redisKey = redisKeyPrefix + writeId;
            Map<String, WriteChatData> chatData = Maps.newHashMap();
            redisCache.setCacheMap(redisKeyPrefix, chatData);
        } else {

            redisKey = redisKeyPrefix + writeId;
            //Map<String, WriteChatData> chatData = redisCache.getCacheMap(redisKey);
            List<WriteChatData> chatList = chatService.getChatDataByWriterId(writeId);
            //List<WriteChatData> chatList = chatData.values().stream().sorted(Comparator.comparingLong(WriteChatData::getId)).collect(Collectors.toList());
            for (WriteChatData entity : chatList) {
                String userContent = entity.getQuestion();
                String assistantContent = entity.getAnswer();

                if (StrUtil.isBlank(userContent) || StrUtil.isBlank(assistantContent)) {
                    continue;
                }

                JSONObject userData = new JSONObject();
                userData.put("chatId", entity.getId());
                userData.put("role","user");
                userData.put("content", userContent);
                userData.put("reference", entity.getReference());
                history.add(userData);

                JSONObject assistantData = new JSONObject();
                assistantData.put("chatId", entity.getId());
                assistantData.put("role","assistant");
                assistantData.put("content", assistantContent);
                history.add(assistantData);
            }
        }

        List<String> fileContent = Lists.newArrayList();
        if (CollUtil.isNotEmpty(reference)) {
            for (String fileKey : reference) {
                Long fileId = Long.parseLong(fileKey);

                FileParserResultDTO fileData = fileParserService.getResultByFileId(fileId);

                if (Objects.nonNull(fileData) && StrUtil.isNotBlank(fileData.getMd_content())) {
                    fileContent.add(fileData.getMd_content());
                }
            }

        }
        Long writeChatId = System.currentTimeMillis();
        if(ObjectUtil.isNotNull(docId)){
            // 保存聊天内容到数据库
            WriteChat writeChat = new WriteChat();
            writeChat.setType(1);
            writeChat.setDocId(docId);
            writeChat.setChatNo(writeId);
            writeChat.setQuestion(question);
            if(CollUtil.isNotEmpty(reference)){
                writeChat.setFileId(CollectionUtil.join(reference, ","));
                writeChat.setReference(JSONUtil.parseArray(fileContent).toString());
            }
            chatService.save(writeChat);
            writeChatId = writeChat.getId();

        }

        // 保存写作聊天内容
        WriteChatData chat = new WriteChatData();
        chat.setId(writeChatId);
        chat.setType(1);
        chat.setDocId(docId);
        chat.setChatNo(writeId);
        chat.setQuestion(question);
        chat.setReference(fileContent);
        redisCache.setCacheMapValue(redisKey, writeChatId.toString(), chat);
        JSONObject apiRequest = new JSONObject();
        apiRequest.put("question", question);
        apiRequest.put("history", history);
        apiRequest.put("reference", fileContent);

        // aiChat算法接口
        String apiUrl = sysConfigMapper.getValueByCode(SysConfigEnum.AI_WRITE_CHAT_URL.getCode());

        WriteStreamData data = new WriteStreamData(writeId, docId, chat.getId());
        return this.streamChatResponse(apiUrl, apiRequest.toJSONString(), data);
    }

    /**
     * 文章校对
     */
    @Override
//    public WriteProofreadAIResp proofread(WriteProofreadAIReq request) {
//
//        String apiUrl = sysConfigMapper.getValueByCode(SysConfigEnum.AI_WRITE_PROOFREAD_URL.getCode());
//
//        String requestBody = JSONUtil.toJsonStr(request);
//
//        WriteProofreadAIResp resp = new WriteProofreadAIResp();
//        try {
//            String requestId = UUID.randomUUID().toString();
//            String responseBody = this.post(requestId, apiUrl, requestBody);
//
//            resp = JSON.parseObject(responseBody, WriteProofreadAIResp.class);
//        } catch (Exception e) {
//            log.info("[文章校对] 算法接口请求失败：{}", e.getMessage());
//        }
//        return resp;
//    }
    public WriteProofreadAIResp proofread(WriteProofreadAIReq request) {

        // 配置值格式：Dify接口地址|API密钥（与文章润色一致，配置key不变）
        String configValue = sysConfigMapper.getValueByCode(SysConfigEnum.AI_WRITE_PROOFREAD_URL.getCode());
        Assert.notBlank(configValue, "文章校对接口未配置");
        String[] configParts = configValue.split("\\|");
        String apiUrl = configParts[0];
        String apiKey = configParts.length > 1 ? configParts[1] : "";

        // 组装 Dify 工作流阻塞模式请求体（inputs 变量名需与 Dify 应用中定义的一致）
        JSONObject inputs = new JSONObject();
        inputs.put("text", StrUtil.nullToEmpty(request.getText()));
        inputs.put("check_list", JSONUtil.toJsonStr(request.getCheck_list()));

        JSONObject difyReq = new JSONObject();
        difyReq.put("inputs", inputs);
        difyReq.put("response_mode", "blocking");
        difyReq.put("user", UUID.randomUUID().toString());

        WriteProofreadAIResp resp = new WriteProofreadAIResp();
        try {
            String requestId = UUID.randomUUID().toString();
            String responseBody = this.postWithAuth(requestId, apiUrl, apiKey, difyReq.toJSONString());
            resp = this.parseDifyProofreadResp(responseBody);
        } catch (Exception e) {
            log.info("[文章校对] Dify接口请求失败：{}", e.getMessage());
        }
        return resp;
    }

    /**
     * 解析 Dify 工作流 blocking 响应，映射为原有校对响应结构
     */
    private WriteProofreadAIResp parseDifyProofreadResp(String responseBody) {
        JSONObject json = JSON.parseObject(responseBody);
        JSONObject data = json.getJSONObject("data");
        Assert.notNull(data, "Dify响应结构错误");
        Assert.isTrue("succeeded".equals(data.getString("status")),
                "Dify工作流执行失败：" + data.getString("error"));

        JSONObject outputs = data.getJSONObject("outputs");
        Assert.notNull(outputs, "Dify工作流输出为空");

        WriteProofreadAIResp resp = new WriteProofreadAIResp();
        resp.setCode(200);
        resp.setMessages("success");
        resp.setFull_content(outputs.getString("full_content"));

        List<WriteProofreadElementData> elementData = Lists.newArrayList();
        JSONArray elements = outputs.getJSONArray("element_data");
        if (Objects.nonNull(elements)) {
            for (int i = 0; i < elements.size(); i++) {
                WriteProofreadElementData element = elements.getObject(i, WriteProofreadElementData.class);
                // Dify 工作流未输出 check_id 时，由后端兜底生成，保证前端可唯一定位每条修正
                if (StrUtil.isBlank(element.getCheck_id())) {
                    element.setCheck_id(UUID.randomUUID().toString());
                }
                elementData.add(element);
            }
        }
        resp.setElement_data(elementData);
        return resp;
    }

    /**
     * 带 Bearer 鉴权的同步 POST（用于 Dify 阻塞模式调用）
     */
    private String postWithAuth(String uuid, String url, String apiKey, String requestBody) {

        log.info("[{}]请求 ===> {} \n{}", uuid, url, requestBody);
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        HttpResponse response = null;
        try {
            response = HttpUtil.createPost(url)
                    .header("Authorization", "Bearer " + apiKey)
                    .body(requestBody)
                    .timeout(300000)
                    .execute();
        } catch (Exception e) {
            log.error("[{}]请求 ===> {}, 失败\n{}", uuid, url, requestBody, e);
        }
        Assert.notNull(response, "请求Dify接口失败");

        int responseStatus = response.getStatus();
        String responseBody = response.body();

        stopWatch.stop();
        log.info("[{}]响应 <=== {} [{} - {}s]\n{}", uuid, url, responseStatus, stopWatch.getTotalTimeSeconds(), responseBody);
        Assert.isTrue(HttpStatus.HTTP_OK == responseStatus, "Dify接口响应失败");

        Assert.notBlank(responseBody, "Dify接口响应内容错误");

        return responseBody;
    }

    @Override
    public List<WriteTemplateWatchAIData> writeWithTemplate(WriteTemplateWatchWebReq req) {
        String apiUrl = sysConfigMapper.getValueByCode(SysConfigEnum.AI_WRITE_TEMPLATE_MATCH_URL.getCode());

        WriteTemplate template = writeTemplateMapper.selectById(req.getTemplateId());
        Assert.notEmpty(template.getTemplateParseContent(), "模板解析内容为空");

        WriteTemplateWatchAIReq apiRequest = new WriteTemplateWatchAIReq();
        apiRequest.setTitle(req.getTitle());
        apiRequest.setContent(req.getContent());
        apiRequest.setTemplate(JSON.parseArray(template.getTemplateParseContent()));

        String requestBody = JSONUtil.toJsonStr(apiRequest);

        List<WriteTemplateWatchAIData> data = Lists.newArrayList();
        try {
            String requestId = UUID.randomUUID().toString();
            String responseBody = this.post(requestId, apiUrl, requestBody);
            WriteTemplateWatchAIResp resp = JSON.parseObject(responseBody, WriteTemplateWatchAIResp.class);
            data = resp.getData();
        } catch (Exception e) {
            log.info("[关键词] 算法接口请求失败：{}", e.getMessage());
        }

        return data;
    }

    @Override
    public List<String> keywordsGenerate(WriteKeywordsGenerateAIReq req) {
        String apiUrl = sysConfigMapper.getValueByCode(SysConfigEnum.AI_WRITE_KEYWORDS_GENERATE_URL.getCode());

        String requestBody = JSONUtil.toJsonStr(req);

        List<String> data = Lists.newArrayList();
        try {
            String requestId = UUID.randomUUID().toString();
            String responseBody = this.post(requestId, apiUrl, requestBody);
            WriteKeywordsGenerateAIResp resp = JSON.parseObject(responseBody, WriteKeywordsGenerateAIResp.class);
            data = resp.getResponse();
        } catch (Exception e) {
            log.info("[关键词] 算法接口请求失败：{}", e.getMessage());
        }

        return data;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveContent(WriteDocSaveReq req) {
        docService.saveContent(req);
    }

    private WriteArticleAIReq buildArticleAIReq(WriteArticleWebReq req) {
        Long docId = req.getDocId();
        List<WriteReferenceData> referenceList = req.getReferenceList();


        // 保存参考文档
        WriteDoc writeDoc = docService.saveReference(docId, referenceList);

        // 引用文档
        List<String> referenceData = Lists.newArrayList();
        if (CollUtil.isNotEmpty(referenceList)) {
            List<WriteReferenceData> uniqueList = referenceList.stream()
                    .distinct()
                    .collect(Collectors.toList());
            for (WriteReferenceData data : uniqueList) {
                Integer type = data.getType();
                Long referenceId = data.getReferenceId();

                Integer docType = Optional.ofNullable(type).orElse(DocTypeEnum.WRITE_LOCAL.getCode());
                // 从上传文件获取文件内容

                if (DocTypeEnum.WRITE_LOCAL.equalsValue(docType)) {
                    FileParserResultDTO fileData = fileParserService.getResultByFileId(referenceId);
                    referenceData.add(fileData.getMd_content());
                } else if (DocTypeEnum.WRITE_MATERIAL.equalsValue(docType)) {
                    WriteMaterial material = materialService.getById(referenceId);
                    if (StrUtil.isNotBlank(material.getMaterialContent())) {
                        referenceData.add(material.getMaterialContent());
                    }

                } else if (DocTypeEnum.WRITE_ARTICLE.equalsValue(docType)
                        || DocTypeEnum.ARTICLE_RECOMMEND.equalsValue(docType)) {

                    //从范文库获取文件内容
                    WriteArticle article = articleService.getById(referenceId);
                    if (StrUtil.isNotBlank(article.getArticleContent())) {
                        referenceData.add(article.getArticleContent());
                    }

                }
            }
        }

        // 大纲
        JSONArray outline = null;
        if (StrUtil.isNotBlank(writeDoc.getOutline())) {
            outline = JSON.parseArray(writeDoc.getOutline());
        }

        // 关键词
        List<String> keywords = Lists.newArrayList();
        if (StringUtils.isNotBlank(writeDoc.getKeywords())) {
            keywords.addAll(Arrays.asList(writeDoc.getKeywords().split(",")));
        }

        // 模板
        String template = null;
        if (Objects.nonNull(writeDoc.getTemplateId())) {
            WriteTemplate writeTemplate = writeTemplateMapper.selectById(writeDoc.getTemplateId());
            if (Objects.nonNull(writeTemplate)) {
                template = writeTemplate.getTemplateContent();
            }
        }

        WriteArticleAIReq aiReq = new WriteArticleAIReq();
        aiReq.setTitle(writeDoc.getTitle());
        aiReq.setSummary(writeDoc.getSummary());
        aiReq.setScene(writeDoc.getScene());
        aiReq.setReason(writeDoc.getReason());
        aiReq.setMain_content(writeDoc.getMatter());
        aiReq.setRemark(writeDoc.getRemark());
        aiReq.setOutline(outline);
        aiReq.setKeywords(keywords);
        aiReq.setReference(referenceData);
        aiReq.setTemplate(template);

        return aiReq;
    }

    private String post(String uuid, String url, String requestBody) {

        log.info("[{}]请求 ===> {} \n{}", uuid, url, requestBody);
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        HttpResponse response = null;
        try {
            response = HttpUtil.createPost(url).body(requestBody).timeout(300000).execute();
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

        return responseBody;
    }

    /**
     * 停止算法流式任务
     */
    public void streamStop(String taskId) {
        WriteStreamSubscription streamSubscription = activeSubscriptions.get(taskId);
        if (Objects.isNull(streamSubscription)) {
            return;
        }
        //todo
        Disposable disposable = streamSubscription.getDisposable();
        if (disposable != null && ! disposable.isDisposed()) {
            Sinks.Many<ServerSentEvent<String>> sink = streamSubscription.getSink();
            if (Objects.nonNull(sink)) {
                sink.tryEmitNext(WriteStreamUtils.createEndEvent(new WriteStreamData(taskId), taskId));
                sink.tryEmitComplete();
            }
            disposable.dispose();
            activeSubscriptions.remove(taskId);
        }
    }


    public Flux<ServerSentEvent<String>> streamChatResponse(String url, String requestBody, WriteStreamData extData) {
        if (Objects.isNull(extData)) {
            extData = new WriteStreamData();
            extData.setWriteId(UUID.randomUUID().toString());
        }

        final StringBuffer answer = new StringBuffer();
        final WriteStreamData eventData = extData;
        final String writeId = extData.getWriteId();

        log.info("[AI写作] {} ===> {} \n{}", writeId, url, requestBody);

        // 创建主事件Sink
        Sinks.Many<ServerSentEvent<String>> mainEventSink = Sinks.many().unicast().onBackpressureBuffer();

        // 1. 先发送开始事件
        mainEventSink.tryEmitNext(WriteStreamUtils.createStartEvent(eventData, writeId));

        // 2. 设置WebClient响应处理
        Disposable disposable = webClient.post()
                .uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToFlux(String.class)
                .filter(WriteStreamUtils::isValidData)
                .map(data -> WriteStreamUtils.parseAndCreateEvent(data, writeId, answer))
                .doFinally((signalType) -> {
                    log.info("streamChatResponse finally triggered with signalType: {}", signalType);
                    saveChatHistoryIfNeeded(eventData, writeId, answer, url);
                })
                .subscribe(
                        event -> mainEventSink.tryEmitNext(event),
                        error -> {
                            saveChatHistoryIfNeeded(eventData, writeId, answer, url);
                            mainEventSink.tryEmitNext(WriteStreamUtils.createErrorEvent(error, eventData, writeId));
                            mainEventSink.tryEmitComplete();
                        },
                        () -> {
                            saveChatHistoryIfNeeded(eventData, writeId, answer, url);
                            mainEventSink.tryEmitNext(WriteStreamUtils.createEndEvent(eventData, writeId));
                            mainEventSink.tryEmitComplete();
                        }
                );

        // 3. 创建并存储订阅
        WriteStreamSubscription subscription = new WriteStreamSubscription(disposable, mainEventSink);
        activeSubscriptions.put(writeId, subscription);

        // 4. 返回Flux，设置超时处理
        return mainEventSink.asFlux()
                .timeout(Duration.ofMinutes(10))
                .onErrorResume(e -> {
                    saveChatHistoryIfNeeded(eventData, writeId, answer, url);
                    mainEventSink.tryEmitNext(WriteStreamUtils.createErrorEvent(e, eventData, writeId));
                    mainEventSink.tryEmitComplete();
                    return Flux.empty();
                })
                .doOnCancel(() -> {
                    // 当客户端主动断开时也发送end事件
                    saveChatHistoryIfNeeded(eventData, writeId, answer, url);
                    if (!subscription.isCancelled()) {
                        mainEventSink.tryEmitNext(WriteStreamUtils.createEndEvent(eventData, writeId));
                        mainEventSink.tryEmitComplete();
                        subscription.cancel();
                    }
                    activeSubscriptions.remove(writeId);
                });
    }

    /**
     * 订阅队列清理
     */
    @Scheduled(fixedRate = 60000) // 每60秒执行一次清理
    public void cleanupInactiveStreams() {
        long now = System.currentTimeMillis();
        long timeout = 600000; // 10分钟超时

        activeSubscriptions.entrySet().removeIf(entry -> {
            WriteStreamSubscription record = entry.getValue();

            // 检查是否已取消
            if (record.isCancelled()) {
                return true;
            }

            // 检查是否超时
            if (now - record.getCreateTime() > timeout) {
                record.getSubscription().cancel();
                record.setCancelled(true);
                log.warn("Auto-cancelled inactive stream: {}", entry.getKey());
                return true;
            }

            return false;
        });
    }


    private void saveChatHistoryIfNeeded(WriteStreamData eventData, String writeId, StringBuffer answer, String url) {
        if (Objects.nonNull(eventData.getChatId()) && answer.length() > 0) {
            String chatId = eventData.getChatId().toString();
            String redisKey = "write-chat-history-" + writeId;
            WriteChatData chat = redisCache.getCacheMapValue(redisKey, chatId);
            chat.setAnswer(answer.toString());

            // 只有ai助手保留聊天记录
            if(sysConfigMapper.getValueByCode(SysConfigEnum.AI_WRITE_CHAT_URL.getCode()).equals(url)){
                WriteChat chatEntity = chatService.getById(chatId);
                if(ObjectUtil.isNotNull(chatEntity)){
                    chatEntity.setAnswer(answer.toString());
                    log.info("保存聊天记录：{}", JSONUtil.toJsonStr(chatEntity));
                    chatService.update(Wrappers.<WriteChat>lambdaUpdate().set(WriteChat::getAnswer, chatEntity.getAnswer()).eq(WriteChat::getId, chatEntity.getId()));
                }
            }

            redisCache.setCacheMapValue(redisKey, chatId, chat);
        }
    }
}
