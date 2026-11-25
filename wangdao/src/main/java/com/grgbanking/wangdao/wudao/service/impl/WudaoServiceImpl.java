package com.grgbanking.wangdao.wudao.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.TimeInterval;
import cn.hutool.core.util.HexUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.digest.HMac;
import cn.hutool.http.HttpException;
import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.grgbanking.wangdao.base.constant.CommonStatusEnum;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.base.exception.BaseException;
import com.grgbanking.wangdao.utils.SnowflakeUtil;
import com.grgbanking.wangdao.wudao.constant.CommonConstants;
import com.grgbanking.wangdao.wudao.entity.dto.AnswerDto;
import com.grgbanking.wangdao.wudao.entity.dto.ArticleInfoDto;
import com.grgbanking.wangdao.wudao.entity.dto.SendMsgDto;
import com.grgbanking.wangdao.wudao.entity.dto.WDConfigDto;
import com.grgbanking.wangdao.wudao.entity.vo.req.*;
import com.grgbanking.wangdao.wudao.entity.vo.resp.ChatDetailResp;
import com.grgbanking.wangdao.wudao.entity.vo.resp.ChatListResp;
import com.grgbanking.wangdao.wudao.entity.vo.resp.CreateChatResp;
import com.grgbanking.wangdao.wudao.entity.vo.resp.FileUploadResp;
import com.grgbanking.wangdao.wudao.enums.RecommendQuestionTypeEnum;
import com.grgbanking.wangdao.wudao.mapper.WdChatInfoMapper;
import com.grgbanking.wangdao.wudao.mapper.WdConversationInfoMapper;
import com.grgbanking.wangdao.wudao.mapper.WdLocalQuestionInfoMapper;
import com.grgbanking.wangdao.wudao.model.*;
import com.grgbanking.wangdao.wudao.service.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.FluxSink;
import reactor.netty.http.client.HttpClient;

import javax.annotation.Resource;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;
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
public class WudaoServiceImpl implements WudaoService {


    @Autowired
    @Qualifier(CommonConstants.CPU_TASK_THREAD_POOL)
    private ThreadPoolTaskExecutor taskExecutor;


    @Resource
    private WdChatInfoMapper wdChatInfoMapper;

    @Resource
    private WdConversationInfoMapper wdConversationInfoMapper;


    @Resource
    private WdConversationInfoServiceImpl wdConversationInfoService;


    @Resource
    private WdArticleInfoService wdArticleInfoService;


    @Resource
    private WdChatInfoService wdChatInfoService;


    @Resource
    private WdConfigCacheService wdConfigCacheService;


    @Resource
    private WdLocalQuestionInfoMapper wdLocalQuestionInfoMapper;


    @Value("${recommend.question.url}")
    private String recommendQuestionUrl;

    @Value("${recommend.question.knowledgeName}")
    private String recommendQuestionKnowledgeName;


    @Value("${wudao.response.timeout}")
    private int responseTimeout;


    /**
     * function：发送消息
     * @param req
     * @return
     */
    @Override
    public Flux<ServerSentEvent<String>> sendMsg(ChatReq req) {
        WDConfigDto wdConfigInfo = new WDConfigDto();
        if (StrUtil.isEmpty(req.getAppId())) {
            wdConfigInfo = wdConfigCacheService.getWDDefaultConfigInfo();
        }else {
            wdConfigInfo = wdConfigCacheService.getWDConfigInfoByAppId(req.getAppId());
        }
        //conversationid为空，则创建新的会话
        if (StrUtil.isEmpty(req.getConversationId())) {
            CreateChatResp chat = this.createChat(CreateChatReq.builder().userId(req.getUserId()).name(req.getQuery()).build(), wdConfigInfo);
            req.setConversationId(chat.getConversationId());
        }
        //发起会话请求
        WDConfigDto finalWdConfigInfo = wdConfigInfo;
        return Flux.create(sink -> {
            //异步请求
            CompletableFuture.runAsync(() -> streamChatResponse(sink, req, finalWdConfigInfo), taskExecutor);
        });
    }


    /**
     * function: 发起会话V2
     * @param req
     * @return
     */
    @Override
    public Flux<ServerSentEvent<String>> sendMsgV2(ChatReq req) {
        //conversationid为空，则创建新的会话
        WDConfigDto wdConfigInfo = wdConfigCacheService.getWDDefaultConfigInfo();
        if (StrUtil.isEmpty(req.getConversationId())) {
            CreateChatResp chat = this.createChat(CreateChatReq.builder().userId(req.getUserId()).name(req.getQuery()).build(), wdConfigInfo);
            req.setConversationId(chat.getConversationId());
        }
        //发起会话请求
        CompletableFuture<Flux<ServerSentEvent<String>>> future =
                CompletableFuture.supplyAsync(() -> streamChatResponseV2(req), taskExecutor)
                        .exceptionally(e -> {
                            log.error("会话请求异常：{}", e);
                            return Flux.error(e);
                        });
        future.join();
        try {
            return future.get();
        } catch (Exception e) {
            log.error("获取会话信息异常：{}", e);
            return Flux.error(e);
        }
    }


    /**
     * function：创建会话
     * @param req
     * @return
     */
    @Override
    public CreateChatResp createChat(CreateChatReq req, WDConfigDto wdConfigInfo) {
        TimeInterval timer = DateUtil.timer();
        MultiValueMap<String, String> reqHeaders = this.getReqHeaders(wdConfigInfo);
        String reqBody = JSONUtil.toJsonStr(req);
        log.info("请求悟道创建会话请求参数：{}", reqBody);
        String body = "";
        try {
            body = HttpRequest.post(wdConfigInfo.createConversationsUrl())
                    .headerMap(reqHeaders.toSingleValueMap(), true).body(reqBody).execute().body();
            log.info("请求悟道创建会话响应：{}, 耗时：{}", body, timer.intervalMs());
        } catch (Exception e) {
            log.error("悟道创建会话异常：{}", ExceptionUtils.getStackTrace(e));
            throw new BaseException("悟道创建会话异常");
        }
        JSONObject jsonObject = JSONUtil.parseObj(body);
        Integer code = jsonObject.getInt("code");
        if (code == 0){
            Object data = jsonObject.get("data");
            String conversationId = JSONUtil.parseObj(data).getStr("conversation_id");
            //创建会话成功，保存会话信息
            WdConversationInfoPO wdConversationInfoPO = new WdConversationInfoPO();
            wdConversationInfoPO.setConversationId(conversationId);
            wdConversationInfoPO.setUserId(req.getUserId());
            wdConversationInfoPO.setName(req.getName());
            wdConversationInfoMapper.insert(wdConversationInfoPO);
            return CreateChatResp.builder().conversationId(conversationId).build();
        } else {
            log.error("悟道创建会话失败！响应：{}", body);
            throw new BaseException("悟道创建会话失败！");
        }
    }


    /**
     * function：查询会话列表
     * @param req
     * @return
     */
    @Override
    public RPage<ChatListResp> chatList(ChatListReq req) {
       /* MultiValueMap<String, String> reqHeaders = this.getReqHeaders();
        String url = wudaoConfig.getConversationsListUrl().replace("{app_id}", wudaoConfig.getAppid())
                .replace("{user_id}", req.getUserId()).replace("{limit}", req.getLimit().toString());
        String body = HttpRequest.get(url).headerMap(reqHeaders.toSingleValueMap(), true).body(JSONUtil.toJsonStr(req)).execute().body();
        JSONObject jsonObject = JSONUtil.parseObj(body);
        Integer code = jsonObject.getInt("code");
        if (code == 0){
            Object data = jsonObject.get("data");
            JSONArray conversationInfo = JSONUtil.parseObj(data).getJSONArray("conversation_info");
            List<ChatListResp> chatListResps = BeanUtil.copyToList(conversationInfo, ChatListResp.class);
            return chatListResps;
        }*/
        //分页查询会话列表
        Page<WdConversationInfoPO> page = new Page<>(req.getPageNo(), req.getPageSize());
        QueryWrapper<WdConversationInfoPO> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(WdConversationInfoPO::getUserId, req.getUserId())
                .eq(WdConversationInfoPO::getIsDeleted, CommonStatusEnum.ENABLE.getStatus())
                .orderByDesc(WdConversationInfoPO::getCreateTime);
        Page<WdConversationInfoPO> pageInfo = wdConversationInfoMapper.selectPage(page, wrapper);
        List<WdConversationInfoPO> records = pageInfo.getRecords();
        List<ChatListResp> collect = BeanUtil.copyToList(records, ChatListResp.class);
        RPage<ChatListResp> result = new RPage(pageInfo.getCurrent(), pageInfo.getSize(), pageInfo.getTotal(), collect);
        return result;
    }


    /**
     * function：查询会话详情
     * @param req
     * @return
     */
    @Override
    public RPage<ChatDetailResp> chatDetail(ChatDetailReq req) {
        /*MultiValueMap<String, String> reqHeaders = this.getReqHeaders();
        String url = wudaoConfig.getConversationDetailUrl().replace("{app_id}", wudaoConfig.getAppid())
                .replace("{user_id}", req.getUserId()).replace("{limit}", req.getLimit().toString())
                .replace("{conversation_id}", req.getConversationId());
        String body = HttpRequest.get(url).headerMap(reqHeaders.toSingleValueMap(), true).body(JSONUtil.toJsonStr(req)).execute().body();
        JSONObject jsonObject = JSONUtil.parseObj(body);
        Integer code = jsonObject.getInt("code");
        if (code == 0){
            Object data = jsonObject.get("data");
            JSONArray messages = JSONUtil.parseArray(data);
            List<ChatDetailResp> messagesResps = BeanUtil.copyToList(messages, ChatDetailResp.class);
            return messagesResps;
        }*/
        //分页查询会话信息
        Page<WdChatInfoPO> page = new Page<>(req.getPageNo(), req.getPageSize());
        QueryWrapper<WdChatInfoPO> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(WdChatInfoPO::getUserId, req.getUserId()).eq(WdChatInfoPO::getConversationId, req.getConversationId())
                .orderByAsc(WdChatInfoPO::getCreateTime);
        Page<WdChatInfoPO> pageInfo = wdChatInfoMapper.selectPage(page, wrapper);
        List<WdChatInfoPO> records = pageInfo.getRecords();
        List<ChatDetailResp> collect = BeanUtil.copyToList(records, ChatDetailResp.class);
        collect.stream().peek(v -> {
            LambdaQueryWrapper<WdArticleInfoPO> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(WdArticleInfoPO::getConversationId, req.getConversationId())
                    .eq(WdArticleInfoPO::getUserId, req.getUserId())
                    .eq(WdArticleInfoPO::getMessageId, v.getMessageId());
            List<WdArticleInfoPO> list = wdArticleInfoService.list(queryWrapper);
            List<ArticleInfoDto> articleInfoDtoList = list.stream().map(m -> {
                ArticleInfoDto articleInfoDto = BeanUtil.copyProperties(m, ArticleInfoDto.class);
                String duplicateSpans = m.getDuplicateSpans();
                JSONArray objects = JSONUtil.parseArray(duplicateSpans);
                List<List<Integer>> spanList = objects.stream().map(k -> {
                    List<Integer> spans = JSONUtil.toList(JSONUtil.toJsonStr(k), Integer.class);
                    return spans;
                }).collect(Collectors.toList());
                articleInfoDto.setDuplicateSpansList(spanList);
                articleInfoDto.setDocumentLocation(JSONUtil.toList(m.getDocumentLocation(), Integer.class));
                return articleInfoDto;
            }).collect(Collectors.toList());
            v.setArticleList(articleInfoDtoList);
        }).collect(Collectors.toList());
        RPage<ChatDetailResp> result = new RPage(pageInfo.getCurrent(), pageInfo.getSize(), pageInfo.getTotal(), collect);
        return result;
    }


    /**
     *  删除会话信息
     * @param req
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteChat(ChatDeleteReq req) {
        WDConfigDto wdConfigInfo = new WDConfigDto();
        if (StrUtil.isEmpty(req.getAppId())) {
            wdConfigInfo = wdConfigCacheService.getWDDefaultConfigInfo();
        }else {
            wdConfigInfo = wdConfigCacheService.getWDConfigInfoByAppId(req.getAppId());
        }
        //删除数据库会话信息
        UpdateWrapper<WdConversationInfoPO> wrapper = new UpdateWrapper<>();
        wrapper.lambda().eq(WdConversationInfoPO::getId, req.getId())
                .eq(WdConversationInfoPO::getIsDeleted, CommonStatusEnum.ENABLE.getStatus())
                .set(WdConversationInfoPO::getIsDeleted, CommonStatusEnum.DISABLE.getStatus());
        wdConversationInfoService.update(wrapper);
        //调用悟道接口删除会话信息
        TimeInterval timer = DateUtil.timer();
        MultiValueMap<String, String> reqHeaders = this.getReqHeaders(wdConfigInfo);
        JSONObject reqBody = JSONUtil.createObj();
        reqBody.putOnce("user_id", req.getUserId());
        log.info("请求悟道删除会话请求参数：{}", JSONUtil.toJsonStr(reqBody));
        String body = "";
        try {
            body = HttpRequest.delete(wdConfigInfo.deleteConversationUrl(req.getConversationId()))
                    .headerMap(reqHeaders.toSingleValueMap(), true).body(JSONUtil.toJsonStr(reqBody)).execute().body();
            log.info("请求悟道删除会话响应：{}, 耗时：{}ms", body, timer.intervalMs());
        } catch (Exception e) {
            log.error("请求悟道删除会话异常：{}", ExceptionUtils.getStackTrace(e));
            throw new BaseException("请求悟道删除会话异常");
        }
        JSONObject jsonObject = JSONUtil.parseObj(body);
        Integer code = jsonObject.getInt("code");
        if (code == 0){
            Boolean data = jsonObject.getBool("data");
            if (data){
                //会话删除成功
                log.info("会话删除成功:conversationId:{}", req.getConversationId());
            }else {
                log.error("会话删除失败:conversationId:{}", req.getConversationId());
                throw new BaseException("删除会话失败");
            }
        }else {
            log.error("悟道删除会话失败！响应：{}", body);
            throw new BaseException("悟道删除会话失败！");
        }
    }


    /**
     * function：停止会话
     * @param req
     */
    @Override
    public void chatStop(ChatStopReq req) {
        WDConfigDto wdConfigInfo = new WDConfigDto();
        if (StrUtil.isEmpty(req.getAppId())) {
            wdConfigInfo = wdConfigCacheService.getWDDefaultConfigInfo();
        }else {
            wdConfigInfo = wdConfigCacheService.getWDConfigInfoByAppId(req.getAppId());
        }
        //调用悟道接口停止会话信息
        TimeInterval timer = DateUtil.timer();
        MultiValueMap<String, String> reqHeaders = this.getReqHeaders(wdConfigInfo);
        JSONObject reqBody = JSONUtil.createObj();
        reqBody.putOnce("user_id", req.getUserId());
        log.info("请求悟道停止会话请求参数：{}", JSONUtil.toJsonStr(reqBody));
        String body = "";
        try {
            body = HttpRequest.post(wdConfigInfo.stopConversationUrl(req.getTaskId()))
                    .headerMap(reqHeaders.toSingleValueMap(), true).body(JSONUtil.toJsonStr(reqBody)).execute().body();
            log.info("请求悟道停止会话响应：{}, 耗时：{}ms", body, timer.intervalMs());
        } catch (Exception e) {
            log.error("请求悟道停止会话异常：{}", ExceptionUtils.getStackTrace(e));
            throw new BaseException("请求悟道停止会话异常");
        }
        JSONObject jsonObject = JSONUtil.parseObj(body);
        Integer code = jsonObject.getInt("code");
        if (code == 0){
            Boolean data = jsonObject.getBool("data");
            if (data){
                //会话删除成功
                log.info("会话停止成功:conversationId:{}", req.getConversationId());
            }else {
                log.error("会话停止失败:conversationId:{}", req.getConversationId());
                throw new BaseException("停止会话失败");
            }
        }else {
            log.error("悟道停止会话失败！响应：{}", body);
            throw new BaseException("悟道停止会话失败！");
        }
    }


    /**
     * 获取推荐问题信息
     * @param req
     * @return
     */
    @Override
    public List<String> recommendQuestion(RecommendQuestionReq req) {
        WDConfigDto wdConfigInfo = new WDConfigDto();
        //查询推荐问题配置
        if (StrUtil.isBlank(req.getAppid())) {
            //获取默认配置
            wdConfigInfo = wdConfigCacheService.getWDDefaultConfigInfo();
        }else {
            //根据appid查询配置
            wdConfigInfo = wdConfigCacheService.getWDConfigInfoByAppId(req.getAppid());
        }

        //根据appid判断推荐问类型获取方式
        Integer recommendQuestionType = wdConfigInfo.getRecommendQuestionType();
        if (RecommendQuestionTypeEnum.CALL_WUDAO.getCode().equals(recommendQuestionType)
            || RecommendQuestionTypeEnum.NO_CONFIG.getCode().equals(recommendQuestionType)) {
            //调用悟道接口获取推荐问题
            List<String> wdRecommendQuestion = this.getWDRecommendQuestion(wdConfigInfo, req.getMessageId(), req.getUserId());
            return wdRecommendQuestion;
        } else if (RecommendQuestionTypeEnum.LOCAL_CONFIG.getCode().equals(recommendQuestionType)) {
            //本地配置获取推荐问题
            LambdaQueryWrapper<WdLocalQuestionInfoPO> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(WdLocalQuestionInfoPO::getAppid, wdConfigInfo.getAppid());
            List<WdLocalQuestionInfoPO> list = wdLocalQuestionInfoMapper.selectList(wrapper);
            List<String> collect = list.stream().map(v -> v.getQuestion()).collect(Collectors.toList());
            return collect;
        } else if (RecommendQuestionTypeEnum.CALL_SERVICE.getCode().equals(recommendQuestionType)) {
            //调用服务获取推荐问题
            List<String> serviceRecommendQuestion = this.getServiceRecommendQuestion(wdConfigInfo, req.getUserId(), req.getQuestion());
            return serviceRecommendQuestion;
        } else {
            return null;
        }

    }


    /**
     * 获取悟道推荐问题
     * @param wdConfigInfo
     * @param messageId
     * @param userId
     * @return
     */
    @Override
    public List<String> getWDRecommendQuestion(WDConfigDto wdConfigInfo, String messageId, String userId) {
        //调用悟道接口获取推荐问题
        TimeInterval timer = DateUtil.timer();
        String url = wdConfigInfo.suggestQuestionUrl(messageId, userId);
        MultiValueMap<String, String> reqHeaders = this.getReqHeaders(wdConfigInfo);
        log.info("请求悟道推荐问请求参数：messageId{}", messageId);
        String body = "";
        try {
            body = HttpRequest.get(url).headerMap(reqHeaders.toSingleValueMap(), true).execute().body();
            log.info("请求悟道推荐问响应：{}, 耗时：{}ms", body, timer.intervalMs());
        } catch (Exception e) {
            log.error("请求悟道推荐问异常：{}", ExceptionUtils.getStackTrace(e));
            throw new BaseException("请求悟道推荐问异常");
        }
        JSONObject jsonObject = JSONUtil.parseObj(body);
        Integer code = jsonObject.getInt("code");
        if (code == 0){
            List<String> questions = jsonObject.getBeanList("data", String.class);
            return questions;
        }else {
            log.error("悟道推荐问失败！");
            return null;
        }
    }


    /**
     * 获取服务推荐问题
     * @param userId
     * @param question
     * @return
     */
    @Override
    public List<String> getServiceRecommendQuestion(WDConfigDto wdConfigInfo, String userId, String question) {
        TimeInterval timer = DateUtil.timer();
        String url = this.recommendQuestionUrl;
        Map<String, String> headers = new HashMap<>();
        headers.put("Access-Key", wdConfigInfo.getAccessKey());
        headers.put("Secret-Key", wdConfigInfo.getSecretKey());
        headers.put("user-id", userId);
        ServiceRecommendQuestionReq req = ServiceRecommendQuestionReq.builder()
                .question(question).knowledgeName(recommendQuestionKnowledgeName).url(wdConfigInfo.getServiceUrl()).build();
        String params = JSONUtil.toJsonStr(req);
        log.info("请求服务推荐问请求参数：{}", params);
        String body = "";
        try {
            body = HttpRequest.post(url).addHeaders(headers).body(params).execute().body();
            log.info("请求服务推荐问响应：{}, 耗时：{}ms", body, timer.intervalMs());
        } catch (Exception e) {
            log.error("请求服务推荐问异常：{}", ExceptionUtils.getStackTrace(e));
            throw new BaseException("请求服务推荐问异常");
        }
        JSONObject jsonObject = JSONUtil.parseObj(body);
        List<String> recommendQuestions = jsonObject.getBeanList("recommend_questions", String.class);
        return recommendQuestions;
    }


    /**
     * 文件上传
     * @param req
     * @return
     */
    @Override
    public FileUploadResp fileUpload(FileUploadReq req) {
        WDConfigDto wdConfigInfo = new WDConfigDto();
        //查询推荐问题配置
        if (StrUtil.isBlank(req.getAppid())) {
            //获取默认配置
            wdConfigInfo = wdConfigCacheService.getWDDefaultConfigInfo();
        }else {
            //根据appid查询配置
            wdConfigInfo = wdConfigCacheService.getWDConfigInfoByAppId(req.getAppid());
        }
        //调用悟道接口上传文件
        TimeInterval timer = DateUtil.timer();
        String url = wdConfigInfo.fileUploadUrl();
        MultiValueMap<String, String> reqHeaders = this.getReqHeaders(wdConfigInfo);
        log.info("请求悟道文件上传接口，文件名：{}", req.getFile().getOriginalFilename());
        String body = "";
        try {
            body = HttpRequest.post(url).headerMap(reqHeaders.toSingleValueMap(), true).body(req.getFile().getBytes()).execute().body();
            log.info("请求悟道文件上传响应：{}, 耗时：{}ms", body, timer.intervalMs());
        } catch (Exception e) {
            log.error("请求悟道文件上传异常：{}", ExceptionUtils.getStackTrace(e));
            throw new BaseException("请求悟道文件上传异常");
        }
        JSONObject jsonObject = JSONUtil.parseObj(body);
        Integer code = jsonObject.getInt("code");
        if (code == 0){
            FileUploadResp fileUploadResp = new FileUploadResp();
            JSONObject data = JSONUtil.parseObj(jsonObject.get("data"));
            fileUploadResp.setFileId(data.getLong("file_id"));
            fileUploadResp.setFileName(data.getStr("file_name"));
            fileUploadResp.setFileUrl(data.getStr("file_url"));
            fileUploadResp.setFileSize(data.getLong("file_size"));
            return fileUploadResp;
        }else {
            log.error("悟道文件上传失败！");
            throw new BaseException("悟道文件上传失败！");
        }
    }

    /**
     * function: 请求悟道接口发起会话
     * @param sink
     * @param req
     */
    public void streamChatResponse(FluxSink<ServerSentEvent<String>> sink, ChatReq req, WDConfigDto wdConfigInfo) {
        MultiValueMap<String, String> headerMap = getReqHeaders(wdConfigInfo);
        SendMsgDto<Object> sendMsgDto = SendMsgDto.builder().conversation_id(req.getConversationId())
                .query(req.getQuery()).user_id(req.getUserId()).response_mode("streaming").files(req.getFiles()).build();

        // 使用自定义的 TcpClient 创建 HttpClient
        HttpClient httpClient = HttpClient.create()
                .responseTimeout(Duration.ofMillis(responseTimeout)); // 读取超时
        WebClient webClient = WebClient.builder().clientConnector(new ReactorClientHttpConnector(httpClient)).build();
        AtomicReference<String> answer = new AtomicReference<>("");
        AtomicReference<String> messageId = new AtomicReference<>("");
        List<WdArticleInfoPO> articleInfoDtoList = new ArrayList<>();
        log.info("sendMsgDto:{}", JSONUtil.toJsonStr(sendMsgDto));

        //保存会话信息
        WdChatInfoPO chatInfoPO = new WdChatInfoPO();
        Long id = SnowflakeUtil.makeId();
        chatInfoPO.setId(id);
        chatInfoPO.setConversationId(req.getConversationId());
        chatInfoPO.setUserId(req.getUserId());
        chatInfoPO.setQuestion(req.getQuery());
        wdChatInfoMapper.insert(chatInfoPO);
        TimeInterval timer = DateUtil.timer();
        // 发起请求
        Disposable disposable = null;
        try {
            disposable = webClient.post()
                    .uri(wdConfigInfo.sendMessagesUrl())
                    .headers(headers -> headers.addAll(headerMap))
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(JSONUtil.toJsonStr(sendMsgDto))
                    .retrieve().bodyToFlux(String.class)
                    .doOnNext(data -> {
                        sink.next(ServerSentEvent.builder(data).build());
                        JSONObject entries = JSONUtil.parseObj(data);
                        String info = entries.getStr("data");
                        if (StrUtil.isNotBlank(info)) {
                            AnswerDto answerDto = JSONUtil.toBean(info, AnswerDto.class);
                            if (StrUtil.isNotBlank(answerDto.getReasoningContent())) {
                                //保存深度思考内容
                                messageId.set(answerDto.getMessageId());
                                chatInfoPO.setReasoningContent(answerDto.getReasoningContent());
                                chatInfoPO.setMessageId(answerDto.getMessageId());
                                try {
                                    wdChatInfoService.saveOrUpdate(chatInfoPO);
                                } catch (Exception e) {
                                    log.error("保存深度思考异常：messageId:{}, error:", answerDto.getMessageId(), e);
                                }

                            } else if (StrUtil.isNotBlank(answerDto.getAnswer())) {
                                //保存答案信息
                                answer.set(answerDto.getAnswer());
                                messageId.set(answerDto.getMessageId());
                                chatInfoPO.setAnswer(answerDto.getAnswer());
                                chatInfoPO.setMessageId(answerDto.getMessageId());
                                try {
                                    wdChatInfoService.saveOrUpdate(chatInfoPO);
                                } catch (Exception e) {
                                    log.error("保存聊天记录异常：messageId:{}, error:", answerDto.getMessageId(), e);
                                }
                            } else {
                                //获取文章信息并保存
                                String metadata = answerDto.getMetadata();
                                JSONArray retrieverResources = JSONUtil.parseObj(metadata).getJSONArray("retriever_resources");
                                if (ObjUtil.isNotNull(retrieverResources)) {
                                    retrieverResources.stream().peek(v -> {
                                        String s = JSONUtil.toJsonStr(v);
                                        WdArticleInfoPO articleInfoDto = JSONUtil.toBean(s, WdArticleInfoPO.class);
                                        Object duplicateSpans = JSONUtil.parseObj(v).get("duplicate_spans");
                                        Object documentLocation = JSONUtil.parseObj(v).get("document_location");
                                        JSONArray objects = JSONUtil.parseArray(duplicateSpans);
                                        List<List<Integer>> collect = objects.stream().map(m -> {
                                            List<Integer> list = JSONUtil.toList(JSONUtil.toJsonStr(m), Integer.class);
                                            return list;
                                        }).collect(Collectors.toList());
                                        if (ObjUtil.isNotNull(documentLocation)) {
                                            articleInfoDto.setDocumentLocation(JSONUtil.toJsonStr(documentLocation));
                                        }
                                        articleInfoDto.setDuplicateSpans(JSONUtil.toJsonStr(collect));
                                        articleInfoDto.setConversationId(req.getConversationId());
                                        articleInfoDto.setUserId(req.getUserId());
                                        articleInfoDto.setMessageId(messageId.get());
                                        articleInfoDto.setCreateTime(DateUtil.parse(JSONUtil.parseObj(v).getStr("created_at"), DatePattern.UTC_SIMPLE_PATTERN));
                                        articleInfoDto.setUpdateTime(DateUtil.parse(JSONUtil.parseObj(v).getStr("updated_at"), DatePattern.UTC_SIMPLE_PATTERN));
                                        articleInfoDtoList.add(articleInfoDto);
                                    }).collect(Collectors.toList());
                                    //保存文章信息
                                    try {
                                        wdArticleInfoService.saveBatch(articleInfoDtoList);
                                    } catch (Exception e) {
                                        log.error("保存引用文章记录异常：messageId:{}, error:", messageId.get(), e);
                                    }
                                }
                            }
                        }
                    })
                    .doOnError(sink::error)
                    .doOnComplete(() -> {
                        log.info("messageId:{}, 耗时：{}ms, answer:{}", messageId.get(), timer.intervalMs(), answer.get());
                        sink.complete();
                    })
                    .subscribe();
        } catch (Exception e) {
            // 关闭连接
            if (ObjUtil.isNotNull(disposable)) {
                disposable.dispose();
            }
        }
    }





    /**
     * function: 请求悟道接口发起会话V2
     * @param req
     * @return
     */
    public Flux<ServerSentEvent<String>> streamChatResponseV2(ChatReq req) {
        WDConfigDto wdConfigInfo = new WDConfigDto();
        if (StrUtil.isEmpty(req.getAppId())) {
            wdConfigInfo = wdConfigCacheService.getWDDefaultConfigInfo();
        }else {
            wdConfigInfo = wdConfigCacheService.getWDConfigInfoByAppId(req.getAppId());
        }
        MultiValueMap<String, String> headerMap = getReqHeaders(wdConfigInfo);
        SendMsgDto<Object> sendMsgDto = SendMsgDto.builder().conversation_id(req.getConversationId())
                .query(req.getQuery()).user_id(req.getUserId()).response_mode("streaming").build();
        // 创建请求体
        WebClient webClient = WebClient.create();
        AtomicReference<String> answer = new AtomicReference<>("");
        // 发起请求
        Flux<ServerSentEvent<String>> serverSentEventFlux = webClient.post()
                .uri(wdConfigInfo.sendMessagesUrl())
                .headers(headers -> headers.addAll(headerMap))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(JSONUtil.toJsonStr(sendMsgDto))
                .retrieve().bodyToFlux(new ParameterizedTypeReference<ServerSentEvent<String>>() {});

        serverSentEventFlux.subscribe(content -> {
            JSONObject entries = JSONUtil.parseObj(content.data());
            String info = entries.getStr("data");
            if (StrUtil.isNotBlank(info)){
                AnswerDto answerDto = JSONUtil.toBean(info, AnswerDto.class);
                if (StrUtil.isNotBlank(answerDto.getAnswer())) {
                    answer.set(answerDto.getAnswer());
                }
            }
            if (content.event().equals("message_end")) {
                WdChatInfoPO chatInfoPO = new WdChatInfoPO();
                chatInfoPO.setConversationId(req.getConversationId());
                chatInfoPO.setUserId(req.getUserId());
                chatInfoPO.setQuestion(req.getQuery());
                chatInfoPO.setAnswer(answer.get());
                wdChatInfoMapper.insert(chatInfoPO);
            }
        });
        return serverSentEventFlux;
    }


    /**
     * 获取接口请求头信息
     * @return
     */
    @NotNull
    private MultiValueMap<String, String> getReqHeaders(WDConfigDto wdConfigInfo) {
        MultiValueMap<String, String> headerMap = new LinkedMultiValueMap<>();
        String dateTime = DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN);
        String requestId = IdUtil.fastUUID();
        String signData = requestId +":" + dateTime;
        HMac hMac = SecureUtil.hmacSha1(wdConfigInfo.getSecretKey());
        byte[] digest = hMac.digest(signData);
        String sign = HexUtil.encodeHexStr(digest);
        headerMap.add("Request-Id", requestId);
        headerMap.add("Request-Time", dateTime);
        headerMap.add("Access-Key", wdConfigInfo.getAccessKey());
        headerMap.add("Access-Sign", sign);
        log.info("请求头信息：{}", headerMap);
        return headerMap;
    }




}
