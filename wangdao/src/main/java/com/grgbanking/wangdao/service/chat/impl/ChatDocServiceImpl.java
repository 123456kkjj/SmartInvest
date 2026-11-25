package com.grgbanking.wangdao.service.chat.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.StopWatch;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpStatus;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.grgbanking.wangdao.base.constant.ModelTypeConstant;
import com.grgbanking.wangdao.base.security.AuthenticationContextHolder;
import com.grgbanking.wangdao.converter.ChatDocConverter;
import com.grgbanking.wangdao.domain.model.ChatAssistant;
import com.grgbanking.wangdao.domain.model.ChatDoc;
import com.grgbanking.wangdao.domain.model.ChatWrite;
import com.grgbanking.wangdao.domain.param.chat.*;
import com.grgbanking.wangdao.mapper.ChatAssistantMapper;
import com.grgbanking.wangdao.mapper.ChatDocMapper;
import com.grgbanking.wangdao.mapper.SysConfigMapper;
import com.grgbanking.wangdao.service.chat.IChatDocService;
import com.grgbanking.wangdao.service.chat.IChatWriteService;
import com.grgbanking.wangdao.utils.HttpSendMessageUtils;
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
import javax.annotation.Resource;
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
public class ChatDocServiceImpl extends ServiceImpl<ChatDocMapper, ChatDoc>
        implements IChatDocService {

    private final ChatDocConverter baseConverter;
    private final ChatAssistantMapper chatModelMapper;
    private final IChatWriteService chatWriteService;
    private final SysConfigMapper sysConfigMapper;

    // 用于存储flux订阅队列
    private final ConcurrentHashMap<Long, Disposable> fluxMap = new ConcurrentHashMap<>();

    private WebClient webClient;

    @Resource
    private WebClient.Builder webClientBuilder;

    @PostConstruct
    private void init() {
        this.webClient = webClientBuilder.build();
    }

    /**
     * 根据流水号获取文档记录
     */
    private ChatDoc getByChatNo(String chatNo){
        return this.getOne(Wrappers.<ChatDoc>lambdaQuery().eq(ChatDoc::getChatNo, chatNo));
    }

    /**
     * 生成流水号
     */
    private String generateChatNo(String chatNo) {
        if (StringUtils.isBlank(chatNo)) {
            chatNo = DateUtil.format(new Date(), DatePattern.PURE_DATETIME_MS_PATTERN).concat(RandomUtil.randomNumbers(3));
        }
        // 流水号格式为yyyyMMddHHmmssSSS+随机3位数
        return chatNo;
    }

    @Override
    public void write(ChatWriteRequest request, HttpServletResponse response) throws InterruptedException {
        Long modelId = request.getModelId();
        String chatNo = request.getChatNo();

        ChatAssistant chatModel = chatModelMapper.selectById(modelId);
        Assert.notNull(chatModel, "模型错误");
        String writeUrl = chatModel.getQuestionUrl();
        Integer modelType = chatModel.getModelType();

        Assert.isTrue(ModelTypeConstant.WRITE.equalsValue(modelType), "模型错误");

        String requestBody = JSONUtil.toJsonStr(request);

        request.setChatNo(chatNo);

        ChatWrite entity = new ChatWrite();
        entity.setChatNo(chatNo);
        entity.setWriteArticle(request.getArticle().toString());
        entity.setWriteText(request.getText());
        entity.setWriteId(request.getId());
        entity.setWriteType(request.getType());
        entity.setWriteExtras(request.getAdd_on());
        entity.setWriteFlag(Boolean.FALSE);
        chatWriteService.save(entity);

        JSONObject responseObj = null;

        if (!chatModel.getStreamType().equals(0)) {
            // 流式响应
            chatAnswer(request, writeUrl, requestBody, entity.getId(), response);
            Map<String, Object> params = new LinkedHashMap<>();
            params.put("dataId", entity.getId());
            params.put("chatNo", chatNo);
            try {
                HttpSendMessageUtils.sendMessageHttpEnd(response, params);
                fluxMap.remove(entity.getId());//移除订阅队列
            } catch (IOException e) {
                log.error("sendMessageHttpBlocking发送消息异常", e);
                throw new RuntimeException(e);
            }
        } else {
            // 非流式响应（不推荐）
            String responseBody = null;
            String remark = null;
            try {
                responseBody = this.post(chatNo, writeUrl, requestBody);
                responseObj = praseJSONObject(responseBody);
            } catch (Exception e) {
                remark = e.getMessage();
                log.info("[写作] 算法接口请求失败：{}", e.getMessage());
            }

            chatWriteService.update(Wrappers.<ChatWrite>lambdaUpdate()
                    .set(Objects.nonNull(responseObj), ChatWrite::getWriteResponse, responseObj.toString())
                    .set(ChatWrite::getRemark, remark)
                    .eq(ChatWrite::getId, entity.getId()));
            ChatWriteResponse chatWriteResponse = new ChatWriteResponse();
            chatWriteResponse.setChatId(entity.getId());
            chatWriteResponse.setChatNo(chatNo);
            chatWriteResponse.setResponse(responseObj);
            try {
                HttpSendMessageUtils.sendMessageHttpBlocking(com.alibaba.fastjson.JSON.toJSONString(chatWriteResponse, SerializerFeature.WriteMapNullValue),response);
            } catch (IOException e) {
                log.error("sendMessageHttpBlocking发送消息异常", e);
                throw new RuntimeException(e);
            }
        }
    }


    /**
     * 关联词功能
     *
     * @param request
     * @return
     */
    @Override
    public ChatOutlineResponse outline(ChatOutlineRequest request) {
        Long modelId = request.getModelId();

        ChatAssistant chatModel = chatModelMapper.selectById(modelId);
        Assert.notNull(chatModel, "模型错误");
        String outlineUrl = chatModel.getKeywordUrl();
        Integer modelType = chatModel.getModelType();

        Assert.isTrue(ModelTypeConstant.WRITE.equalsValue(modelType), "模型错误");

        String requestBody = JSONUtil.toJsonStr(request);

        String chatNo = this.generateChatNo(null);
        JSONArray responseContent = null;

        try {
            String responseBody = this.post(chatNo, outlineUrl, requestBody);
            JSONObject responseObj = JSON.parseObject(responseBody);
            responseContent = responseObj.getJSONArray("response");
        } catch (Exception e) {
            log.info("[关键词] 算法接口请求失败：{}", e.getMessage());
        }

        ChatOutlineResponse response = new ChatOutlineResponse();
        response.setChatNo(chatNo);
        response.setResponse(responseContent);
        return response;
    }

    @Override
    public Long saveOrUpdate(SaveArticleRequest request) {

        String chatNo = request.getChatNo();
        ChatDoc entity = this.getByChatNo(chatNo);

        request.setContent(JSON.parseArray(request.getContent()).toJSONString());
        if (Objects.isNull(entity)) {
            // 新增
            entity = baseConverter.saveRequestToEntity(request);
            this.save(entity);
        } else {
            // 更新
            baseConverter.updateRequestToEntity(request, entity);
            this.updateById(entity);

            // 标识文档记录flag
            chatWriteService.update(Wrappers.<ChatWrite>lambdaUpdate().set(ChatWrite::getWriteFlag, Boolean.TRUE).eq(ChatWrite::getId, request.getChatId()));
        }

        return entity.getId();
    }

    @Override
    public void delete(Long id) {
        ChatDoc entity = this.getById(id);
        Assert.notNull(entity, "[删除问答文档]未找到问答文档，id:" + id);
        this.removeById(entity);
    }

    @Override
    public GetArticleResponse getDoc(Long id) {
        ChatDoc entity = this.getById(id);
        GetArticleResponse response = baseConverter.entityToResponse(entity);
        response.setResponse(JSON.parse(entity.getContent()));
        return response;
    }

    @Override
    public List<GetArticleResponse> listArticle(GetArticleRequest request) {
        Long userId = AuthenticationContextHolder.getUserId();
        List<ChatDoc> chatDocs = baseMapper.selectList(Wrappers.<ChatDoc>lambdaQuery()
                .select(ChatDoc.class, chatDoc -> !"content".equals(chatDoc.getColumn()))
                .eq(ChatDoc::getCreateId, userId)
                .orderByDesc(ChatDoc::getUpdateTime)
        );
        return baseConverter.entitiesToListResponses(chatDocs);
    }

    @Override
    public List<ChatWrite> writeRecords(String chatNo, String writeType) {
        return chatWriteService.list(Wrappers.<ChatWrite>lambdaQuery()
                .eq(ChatWrite::getChatNo, chatNo)
                .eq(ChatWrite::getWriteType, writeType)
                .eq(ChatWrite::getWriteFlag, Boolean.TRUE)
                .orderByDesc(ChatWrite::getCreateTime));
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

    private void chatAnswer(BaseChatRequest questionRequest, String url, String requestBody, Long chatId, HttpServletResponse response) throws InterruptedException {
        String uuid = questionRequest.getChatNo();
        log.info("请求 {} ===> {} \n{}", uuid, url, requestBody);
        boolean noSave = Boolean.FALSE;
        IService<ChatWrite> _that = chatWriteService;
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
                .body(Mono.just(requestBody), String.class)
                .retrieve()
                .bodyToFlux(DataBuffer.class)
                .doFinally(event -> {
                    try {
                        System.out.println("===问答内容结束" + event.toString() + "===");
                        if (isOnNext.get()) {
                            HttpSendMessageUtils.sendMessageHttpStart(response, null);// 1状态码代表回答内容开始
                            isOnNext.set(false);
                        }
                        if (event.toString().contains("onComplete")) { //
                            if (!noSave) {
                                String answer;
                                if (responseAll.length() > 0) {
                                    JSONObject jsonObject = new JSONObject();
                                    jsonObject.put("response", responseAll.toString());
                                    answer = jsonObject.toJSONString();
                                } else {
                                    answer = responses[0];
                                }
                                if (StringUtils.isNotBlank(answer)) {
                                    _that.update(Wrappers.<ChatWrite>lambdaUpdate()
                                            .set(ChatWrite::getWriteResponse, answer)
                                            .eq(ChatWrite::getId, chatId));
                                }
                            }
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
                        System.out.println("===问答内容取消===");
                        if (isOnNext.get()) {
                            HttpSendMessageUtils.sendMessageHttpStart(response, null);// 1状态码代表回答内容开始
                            isOnNext.set(false);
                        }

                        if (!noSave) {
                            String answer;
                            if (responseAll.length() > 0) {
                                JSONObject jsonObject = new JSONObject();
                                jsonObject.put("response", responseAll.toString());
                                answer = jsonObject.toJSONString();
                            } else {
                                answer = responses[0];
                            }
                            if (StringUtils.isNotBlank(answer)) {
                                _that.update(Wrappers.<ChatWrite>lambdaUpdate()
                                        .set(ChatWrite::getWriteResponse, answer)
                                        .eq(ChatWrite::getId, chatId));
                            }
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
                        try {
                            HttpSendMessageUtils.sendMessageHttpStart(response, null);// 1状态码代表回答内容开始
                        } catch (IOException ex) {
                            log.error("sendMessageHttp发送消息异常", ex);
                            throw new RuntimeException(ex);
                        }
                        isOnNext.set(false);
                    }
                    log.error("[{}]请求 {} ===> {}, 失败", uuid, url, requestBody, e);
                    String remark = "请求算法接口失败";
                    if (!noSave) {
                        JSONObject jsonObject = new JSONObject();
                        jsonObject.put("response", remark);
                        _that.update(Wrappers.<ChatWrite>lambdaUpdate()
                                .set(ChatWrite::getWriteResponse, jsonObject.toJSONString())
                                .set(ChatWrite::getRemark, remark)
                                .eq(ChatWrite::getId, chatId));
                    }
                    try {
                        HttpSendMessageUtils.sendMessageHttpError(response, remark);
                    } catch (IOException ex) {
                        log.error("sendMessageHttp发送消息异常", ex);
                        throw new RuntimeException(ex);
                    }
                })
                .doOnNext(buffer -> {
                    if (isOnNext.get()) {
                        try {
                            HttpSendMessageUtils.sendMessageHttpStart(response, null);// 1状态码代表回答内容开始
                        } catch (IOException ex) {
                            log.error("sendMessageHttp发送消息异常", ex);
                            throw new RuntimeException(ex);
                        }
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
                        log.info("序号：{}，{}", index, answerVal);

                        // 如果返回内容包括多个}[SEP][SEP]{这样的符号，需要循环分割处理
                        do {
                            String answerTmp = null;
                            String answer = answerVal;
                            if (answer.contains(sepTail)) { // 只包含}[SEP]结束符号  例如：内容}[SEP]
                                String[] answers = answer.split(sepTailEscape);
                                if (answers.length > 1) {
                                    if (answers[0].contains(sepHead)) { // 包含[SEP]{开始符号
                                        responseTmp.setLength(0); // 清空临时字符缓存
                                        responseTmp.append(answers[0].replace(sep, "")).append(rightBrace);
                                        answer = responseTmp.toString();
                                        answerTmp = answerVal.substring(answers[0].length() + sepTail.length());
                                    } else {
                                        responseTmp.append(answers[0] + rightBrace);
                                        answer = responseTmp.toString();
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
                                answer = answer.replace("�", ""); // 替换乱码
                                if (!noSave && jsonObject.containsKey("response")) {
                                    Object respObj = jsonObject.get("response");
                                    if (respObj instanceof String) {
                                        responseAll.append(jsonObject.getString("response"));
                                    } else {
                                        responses[0] = answer;
                                    }
                                }
                                try {
                                    HttpSendMessageUtils.sendMessageHttp(answer, response);
                                } catch (IOException ex) {
                                    log.error("sendMessageHttp发送消息异常", ex);
                                    throw new RuntimeException(ex);
                                }
                            } catch (Exception e) {
                            }
                            if (answerTmp == null) {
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
    }

    @Override
    public void writeStop(Long chatId){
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
     * 解析可能含有多个json字符串
     */
    private JSONObject praseJSONObject(String body) {
        JSONObject jsonObject = new JSONObject();
        String leftSign = "{"; // json左大括号
        String rightSign = "}"; // json右大括号
        if (body.contains(leftSign) && body.contains(rightSign)) {
            System.out.println("body="  + body);
            int leftNum = 0; // 左大括号计数
            int rightNum = 0; // 右大括号计数
            StringBuilder answerAll = new StringBuilder(); // 全部回答内容
            StringBuilder responseAll = new StringBuilder(); // 全部响应内容
            for (int i = 0; i < body.length(); i++) {
                char word = body.charAt(i);
                if (leftSign.equals(String.valueOf(word))) {
                    leftNum++;
                }
                if (rightSign.equals(String.valueOf(word))) {
                    rightNum++;
                }
                if (leftNum > 0) {
                    answerAll.append(word);
                }

                if (leftNum > 0) {
                    if (leftNum == rightNum) { // 完整json数据
                        // com.alibaba.fastjson.JSONException: not close json text, token : {
                        JSONObject jsonObj = JSON.parseObject(answerAll.toString());
                        if (jsonObj.containsKey("response")) {
                            responseAll.append(jsonObj.getString("response"));
                        }
                        leftNum = rightNum = 0;
                        answerAll.setLength(0); // 清空
                    }
                }
            }
            if (responseAll.length() > 0) {
                body = responseAll.toString();
            }
        }
        jsonObject = JSON.parseObject(body);
        return jsonObject;
    }
}
