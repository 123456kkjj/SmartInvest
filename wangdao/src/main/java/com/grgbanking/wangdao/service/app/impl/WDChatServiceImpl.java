package com.grgbanking.wangdao.service.app.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.TimeInterval;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.grgbanking.wangdao.base.constant.WDRecommendQuestionTypeConstant;
import com.grgbanking.wangdao.base.exception.BaseException;
import com.grgbanking.wangdao.base.security.AuthenticationContextHolder;
import com.grgbanking.wangdao.domain.model.AppWDChatComment;
import com.grgbanking.wangdao.domain.param.app.*;
import com.grgbanking.wangdao.domain.param.file.WDFileUploadReq;
import com.grgbanking.wangdao.domain.param.file.WDFileUploadResponse;
import com.grgbanking.wangdao.service.app.IWDChatService;
import com.grgbanking.wangdao.service.app.IWDCommentService;
import com.grgbanking.wangdao.service.app.IWDConfigService;
import com.grgbanking.wangdao.utils.WriteStreamUtils;
import com.grgbanking.wangdao.wudao.entity.vo.req.ServiceRecommendQuestionReq;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @company 广州广电运通智能科技有限公司
 * @ClassName WudaoServiceImpl
 * @Description
 * @Author xiaoma
 * @Date 2025/4/30 13:47
 * @Version 1.0
 */

@Service
@Slf4j
public class WDChatServiceImpl implements IWDChatService {

    @Resource
    private IWDConfigService configService;
    @Resource
    private IWDCommentService commentService;

    @Value("${recommend.question.knowledgeName}")
    private String recommendQuestionKnowledgeName;

    private WebClient webClient;
    @Resource
    private WebClient.Builder webClientBuilder;
    @PostConstruct
    private void init() {
        this.webClient = webClientBuilder.build();
    }

    /**
     * function：发送消息
     * @param req
     * @return
     */
    @Override
    public Flux<ServerSentEvent<String>> sendMsg(WDConversationChatReq req) {
        //conversationid为空，则创建新的会话
        if (StrUtil.isEmpty(req.getConversationId())) {
            WDConversationCreateResp chat = this.createConversation(new WDConversationCreateReq(req.getConfigId(), req.getQuery()));
            req.setConversationId(chat.getConversationId());
        }

        return streamChatResponse(req);
    }

    /**
     * function：创建会话
     * @param req
     * @return
     */
    @Override
    public WDConversationCreateResp createConversation(WDConversationCreateReq req) {

        Long userId = AuthenticationContextHolder.getUserId();
        WDConfigRemoteDTO config = configService.remoteInfo(req.getConfigId());
        MultiValueMap<String, String> reqHeaders = config.reqHeaders();

        JSONObject reqBody = new JSONObject();
        reqBody.put("user_id", userId);
        reqBody.put("name", req.getName());

        log.info("请求悟道创建会话请求参数：url:{}, body:{}, header: {}", config.createConversationsUrl(), reqBody, reqHeaders);
        String body = HttpRequest.post(config.createConversationsUrl())
                .headerMap(reqHeaders.toSingleValueMap(), true).body(reqBody.toString()).execute().body();
        log.info("请求悟道创建会话响应参数：{}", body);
        JSONObject jsonObject = JSON.parseObject(body);
        Integer code = jsonObject.getInteger("code");
        if (code == 0){
            JSONObject data = jsonObject.getJSONObject("data");
            String conversationId = data.getString("conversation_id");

            return new WDConversationCreateResp(conversationId);
        } else {
            log.error("悟道创建会话失败！,响应：{}", body);
            String errorMsg = jsonObject.getString("msg");
            throw new BaseException("悟道创建会话失败！错误信息：" + errorMsg);
        }
    }


    /**
     * function：查询会话列表
     * @param req
     * @return
     */
    @Override
    public List<WDConversationListResp> conversationList(WDConversationListReq req) {

        Long userId = AuthenticationContextHolder.getUserId();
        WDConfigRemoteDTO config = configService.remoteInfo(req.getConfigId());

        MultiValueMap<String, String> reqHeaders = config.reqHeaders();
        JSONObject reqBody = new JSONObject();
        reqBody.put("user_id", userId);
        log.info("请求悟道会话列表 - 参数：{}, header: {}", reqBody, reqHeaders);
        String body = HttpRequest.get(config.conversationsListUrl(userId.toString(), req.getLimit()))
                .headerMap(reqHeaders.toSingleValueMap(), true).body(reqBody.toString()).execute().body();
        log.info("请求悟道会话列表 - 响应：{}", body);
        JSONObject jsonObject = JSON.parseObject(body);
        Integer code = jsonObject.getInteger("code");

        List<WDConversationListResp> list = Lists.newArrayList();
        if (code == 0){
            JSONObject data = jsonObject.getJSONObject("data");
            if (Objects.nonNull(data)) {
                JSONArray conversationInfo = data.getJSONArray("conversation_info");

                for (int i = 0; i < conversationInfo.size(); i++) {
                    JSONObject info = conversationInfo.getJSONObject(i);
                    WDConversationListResp resp = new WDConversationListResp();
                    resp.setConversationId(info.getString("conversation_id"));
                    resp.setName(info.getString("name"));
                    resp.setCreateTime(info.getString("created_at"));
                    resp.setUpdateTime(info.getString("updated_at"));
                    list.add(resp);
                }
            }
        } else {
            log.error("悟道查询会话失败！,响应：{}", body);
            String errorMsg = jsonObject.getString("msg");
            throw new BaseException("悟道查询会话失败！错误信息：" + errorMsg);
        }

        return list;
    }


    /**
     * function：查询会话详情
     * @param req
     * @return
     */
    @Override
    public List<WDConversationDetailResp> conversationDetail(WDConversationDetailReq req) {

        Long userId = AuthenticationContextHolder.getUserId();
        WDConfigRemoteDTO config = configService.remoteInfo(req.getConfigId());
        MultiValueMap<String, String> reqHeaders = config.reqHeaders();

        String apiUrl = config.conversationDetailUrl(req.getConversationId(), userId.toString(), req.getLimit());
        log.info("请求悟道会话详情 - 参数：{}, header: {}", apiUrl, reqHeaders);
        String body = HttpRequest.get(apiUrl)
                .headerMap(reqHeaders.toSingleValueMap(), true).execute().body();
        log.info("请求悟道会话详情 - 响应：{}", body);
        JSONObject jsonObject = JSON.parseObject(body);
        Integer code = jsonObject.getInteger("code");

        // 反馈记录
        Map<String, AppWDChatComment> commentData = commentService.getCommentDetailsByConversationId(req.getConversationId())
                .stream().collect(Collectors.toMap(AppWDChatComment::getMessageId, appWDChatComment -> appWDChatComment));

        List<WDConversationDetailResp> list = Lists.newArrayList();
        if (code == 0){
            JSONArray data = jsonObject.getJSONArray("data");
            if (Objects.nonNull(data)) {
                for (int i = 0; i < data.size(); i++) {
                    JSONObject info = data.getJSONObject(i);
                    WDConversationDetailResp detail = info.to(WDConversationDetailResp.class);
                    detail.setCommentInfo(commentData.get(detail.getMessage_id()));
                    list.add(detail);
                }
            }
        } else {
            log.error("悟道查询会话详情失败！,响应：{}", body);
            String errorMsg = jsonObject.getString("msg");
            throw new BaseException("悟道查询会话详情失败！错误信息：" + errorMsg);
        }

        return list;
    }


    /**
     *  删除会话信息
     * @param req
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteConversation(WDConversationDeleteReq req) {

        Long userId = AuthenticationContextHolder.getUserId();
        WDConfigRemoteDTO config = configService.remoteInfo(req.getConfigId());

        MultiValueMap<String, String> reqHeaders = config.reqHeaders();
        JSONObject reqBody = new JSONObject();
        reqBody.put("user_id", userId);
        log.info("请求悟道删除会话请求参数：{}, header: {}", reqBody, reqHeaders);
        String body = HttpRequest.delete(config.deleteConversationUrl(req.getConversationId()))
                .headerMap(reqHeaders.toSingleValueMap(), true).body(reqBody.toString()).execute().body();
        log.info("请求悟道删除会话响应：{}", body);
        JSONObject jsonObject = JSON.parseObject(body);
        Integer code = jsonObject.getInteger("code");
        if (code == 0){
            Boolean data = jsonObject.getBoolean("data");
            if (data){
                //会话删除成功
                log.info("会话删除成功:conversationId:{}", req.getConversationId());
            }else {
                log.error("会话删除失败:conversationId:{}", req.getConversationId());
                throw new BaseException("删除会话失败");
            }
        }else {
            log.error("悟道会话删除失败！,响应：{}", body);
            String errorMsg = jsonObject.getString("msg");
            throw new BaseException("悟道会话删除失败！错误信息：" + errorMsg);
        }
    }


    /**
     * function：停止会话
     * @param req
     */
    @Override
    public void stopConversation(WDConversationStopReq req) {

        Long userId = AuthenticationContextHolder.getUserId();

        String taskId = req.getTaskId();

        WDConfigRemoteDTO config = configService.remoteInfo(req.getConfigId());
        MultiValueMap<String, String> reqHeaders = config.reqHeaders();

        JSONObject reqBody = new JSONObject();
        reqBody.put("user_id", userId.toString());

        String apiUrl = config.stopConversationUrl(taskId);

        log.info("[悟道问答] 会话停止 - 请求 ===> {}：\n{}, header: {}", apiUrl, reqBody, reqHeaders);
        String respBody = HttpRequest.post(apiUrl)
                .headerMap(reqHeaders.toSingleValueMap(), true).body(reqBody.toString()).execute().body();
        JSONObject jsonObject = JSON.parseObject(respBody);
        log.info("[悟道问答] 会话停止 - 响应 <=== {}：\n{}", apiUrl, respBody);
        Integer code = jsonObject.getInteger("code");
        if (code == 0){
            Boolean data = jsonObject.getBoolean("data");
            if (data){
                //会话删除成功
                log.info("会话停止成功:taskId:{}", taskId);
            }else {
                log.error("会话停止失败:taskId:{}", taskId);
                throw new BaseException("停止会话失败");
            }
        }else {
            log.error("悟道停止会话失败！,响应：{}", respBody);
            String errorMsg = jsonObject.getString("msg");
            throw new BaseException("悟道停止会话失败！错误信息：" + errorMsg);
        }
    }

    @Override
    public WDFileUploadResponse fileUpload(WDFileUploadReq req) {
        WDConfigRemoteDTO config = configService.remoteInfo(req.getConfigId());
        MultiValueMap<String, String> reqHeaders = config.reqHeaders();
        String apiUrl = config.fileUploadUrl();
        try {
            // 发送 [multipart/form-data]请求
            log.info("[悟道问答] 文件上传 - 请求 ===> {}, file name:{}, header: {}", apiUrl, req.getFile().getOriginalFilename(), reqHeaders);
            String body = HttpRequest.post(apiUrl)
                    .headerMap(reqHeaders.toSingleValueMap(), true)
                    .form("file", req.getFile().getBytes(), req.getFile().getOriginalFilename())
                    .execute()
                    .body();
            log.info("[悟道问答] 文件上传 - 响应 <=== {}：\n{}", apiUrl, body);

            // 解析响应
            JSONObject jsonObject = JSON.parseObject(body);
            Integer code = jsonObject.getInteger("code");

            if (code == 0) {
                JSONObject data = jsonObject.getJSONObject("data");
                WDFileUploadResponse response = new WDFileUploadResponse();
                response.setFileId(data.getLong("file_id"));
                response.setFileName(data.getString("file_name"));
                response.setFileUrl(data.getString("file_url"));
                response.setFileSize(data.getLong("file_size"));
                String createdAtStr = data.getString("created_at");
                String updatedAtStr = data.getString("updated_at");

                // 格式化时间
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

                if (createdAtStr != null) {
                    response.setCreateAt(LocalDateTime.parse(createdAtStr, formatter));
                }

                if (updatedAtStr != null) {
                    response.setUpdateAt(LocalDateTime.parse(updatedAtStr, formatter));
                }

                return response;

            } else {
                log.error("悟道上传文件失败！响应：{}", body);
                String errorMsg = jsonObject.getString("msg");
                throw new BaseException("悟道上传文件失败！错误信息：" + errorMsg);
            }

        } catch (IOException e) {
            log.error("文件上传请求失败", e);
            throw new BaseException("文件上传失败，IO异常：" + e.getMessage());
        }
    }

    @Override
    public List<String> recommendQuestion(WDRecommendQuestionReq req) {
        WDConfigDetailVO configDetailVO = configService.detail(req.getConfigId());

        //根据配置信息获取推荐问题获取类型 【0无配置1悟道2本地3远程】
        Integer recommendQuestionType = configDetailVO.getRecommendQuestionType();

        if (!configDetailVO.isRecommendQuestionFlag()) {
            return null;
        }

        if (WDRecommendQuestionTypeConstant.CALL_WUDAO.getCode().equals(recommendQuestionType)) {
            return this.getRecommendQuestion(req);
        } else if (WDRecommendQuestionTypeConstant.LOCAL_CONFIG.getCode().equals(recommendQuestionType)) {
            // 本地配置获取推荐问题
            return configDetailVO.getRecommendQuestionList();
        } else if (WDRecommendQuestionTypeConstant.CALL_SERVICE.getCode().equals(recommendQuestionType)) {
            return this.getServiceRecommendQuestion(configDetailVO, req.getUserId(), req.getQuestion());
        } else {
            return null;
        }
    }

    /**
     * 悟道推荐问题获取
     * @param req
     * @return
     */
    @Override
    public List<String> getRecommendQuestion(WDRecommendQuestionReq req) {
        Long userId = AuthenticationContextHolder.getUserId();
        WDConfigRemoteDTO config = configService.remoteInfo(req.getConfigId());
        MultiValueMap<String, String> reqHeaders = config.reqHeaders();

        JSONObject reqBody = new JSONObject();
        reqBody.put("user_id", userId);
        reqBody.put("conversation_id", req.getConversationId());

        log.info("请求悟道推荐问题请求参数：{}, header: {}", reqBody, reqHeaders);
        String body = HttpRequest.get(config.suggestedQuestionUrl(req.getMessageId(), req.getUserId()))
                .headerMap(reqHeaders.toSingleValueMap(), true).body(reqBody.toString()).execute().body();
        log.info("请求悟道推荐问题响应参数：{}", body);
        JSONObject jsonObject = JSON.parseObject(body);
        Integer code = jsonObject.getInteger("code");
        if (code == 0){
            JSONArray dataArray = jsonObject.getJSONArray("data");
            return dataArray.toList(String.class);
        } else {
            log.error("悟道推荐问题获取失败！,响应：{}", body);
            String errorMsg = jsonObject.getString("msg");
            throw new BaseException("悟道推荐问题获取失败！错误信息：" + errorMsg);
        }
    }

    /**
     * 获取服务推荐问题
     * @param userId
     * @param question
     * @return
     */
    @Override
    public List<String> getServiceRecommendQuestion(WDConfigDetailVO wdConfigInfo, String userId, String question) {
        TimeInterval timer = DateUtil.timer();
        String url = wdConfigInfo.getRecommendQuestionUrl();
        Map<String, String> headers = new HashMap<>();
        headers.put("Access-Key", wdConfigInfo.getAccessKey());
        headers.put("Secret-Key", wdConfigInfo.getSecretKey());
        headers.put("user-id", userId);
        ServiceRecommendQuestionReq req = ServiceRecommendQuestionReq.builder()
                .question(question).knowledgeName(recommendQuestionKnowledgeName).url(wdConfigInfo.getServerUrl()).build();
        String params = JSON.toJSONString(req);
        log.info("请求服务推荐问请求参数：{}, header: {}", params, headers);
        String body = "";
        try {
            body = HttpRequest.post(url).addHeaders(headers).body(params).execute().body();
            log.info("请求服务推荐问响应：{}, 耗时：{}ms", body, timer.intervalMs());
        } catch (Exception e) {
            log.error("请求服务推荐问异常：{}", ExceptionUtils.getStackTrace(e));
            throw new BaseException("请求服务推荐问异常");
        }
        JSONObject jsonObject = JSON.parseObject(body);
        List<String> recommendQuestions = jsonObject.getList("recommend_questions", String.class);
        return recommendQuestions;
    }

    public Flux<ServerSentEvent<String>> streamChatResponse(WDConversationChatReq req) {

        Long userId = AuthenticationContextHolder.getUserId();
        WDConfigRemoteDTO config = configService.remoteInfo(req.getConfigId());
        MultiValueMap<String, String> headerMap = config.reqHeaders();

        List<WDApiChatFileDTO> reqFiles = Optional.ofNullable(req.getFiles())
                .orElse(Collections.emptyList())
                .stream()
                .map(file -> new WDApiChatFileDTO(file.getFileId(), file.getFileName(), file.getFileUrl()))
                .collect(Collectors.toList());

        if (StringUtils.isBlank(req.getResponseMode())){
            req.setResponseMode("streaming");
        }

        WDApiChatMessageReq<Object> sendMsgDto = WDApiChatMessageReq.builder()
                .user_id(userId.toString())
                .conversation_id(req.getConversationId())
                .query(req.getQuery())
                .response_mode(req.getResponseMode())
                .files(reqFiles)
                .inputs(req.getInputs())
                .build();

        String apiURl = config.chatMessagesUrl();
        log.info("[悟道问答] 会话 -请求 ===> {}: \n{}, header: {}", apiURl, JSON.toJSONString(sendMsgDto), headerMap);

        return webClient.post()
                .uri(apiURl)
                .headers(headers -> headers.addAll(headerMap))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(JSON.toJSONString(sendMsgDto))
                .retrieve()
                .bodyToFlux(String.class)
                .onErrorResume( e -> {
                    log.error("[悟道问答] 会话 - 流式异常", e);
                    return Flux.empty();
                })
                // 过滤数据
                .filter(WriteStreamUtils::isValidData)
                // 处理数据
                .map(data -> {
                    return ServerSentEvent.builder(data)
                            .event("message")
                            .id(UUID.randomUUID().toString())
                            //.comment(null)
                            .build();
                });

    }
}
