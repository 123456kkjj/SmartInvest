package com.grgbanking.wangdao.service.chat.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.grgbanking.wangdao.base.constant.ChatRecordTypeConstant;
import com.grgbanking.wangdao.base.security.AuthenticationContextHolder;
import com.grgbanking.wangdao.domain.model.ChatAssistant;
import com.grgbanking.wangdao.domain.model.ChatRecord;
import com.grgbanking.wangdao.domain.model.SysUser;
import com.grgbanking.wangdao.domain.param.chat.ChatFeedbackContentRequest;
import com.grgbanking.wangdao.domain.param.chat.ChatRecordDetailResponse;
import com.grgbanking.wangdao.domain.param.chat.ChatRecordExportModel;
import com.grgbanking.wangdao.domain.param.chat.ChatRecordQueryResponse;
import com.grgbanking.wangdao.domain.param.model.PageQueryChatRecord;
import com.grgbanking.wangdao.mapper.ChatRecordMapper;
import com.grgbanking.wangdao.service.chat.IChatRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Service;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatRecordServiceImpl extends ServiceImpl<ChatRecordMapper, ChatRecord>
        implements IChatRecordService {

    @Override
    public void deleteById(Long id) {
        this.removeById(id);
    }

    @Override
    public void deleteByChatNo(String chatNo) {
        this.remove(Wrappers.<ChatRecord>lambdaQuery().eq(ChatRecord::getChatNo, chatNo));
    }

    @Override
    public IPage<ChatRecordQueryResponse> pageQuery(PageQueryChatRecord request) {
        //构建分页参数
        Page<ChatRecord> page = new Page<>(request.getPageNo(), request.getPageSize());
        return this.baseMapper.selectJoinPage(page, ChatRecordQueryResponse.class, new MPJLambdaWrapper<ChatRecord>()
                .leftJoin(ChatAssistant.class, ChatAssistant::getId, ChatRecord::getModelId)
                .leftJoin(SysUser.class, SysUser::getId, ChatRecord::getUserId)
                .selectAll(ChatRecord.class)
                .selectAs(SysUser::getUsername, ChatRecordQueryResponse::getUserLoginName)
                .selectAs(SysUser::getNickName, ChatRecordQueryResponse::getUserNickName)
                .selectAs(SysUser::getPhone, ChatRecordQueryResponse::getUserPhone)
                .selectAs(ChatAssistant::getModelName, ChatRecordQueryResponse::getModelName)

                .like(StringUtils.isNotBlank(request.getModelName()), ChatAssistant::getModelName, request.getModelName())
                .like(StringUtils.isNotBlank(request.getUserLoginName()), SysUser::getUsername, request.getUserLoginName())
                .like(StringUtils.isNotBlank(request.getUserNickName()), SysUser::getNickName, request.getUserNickName())
                .like(StringUtils.isNotBlank(request.getUserPhone()), SysUser::getPhone, request.getUserPhone())

                .like(StringUtils.isNotBlank(request.getChatNo()), ChatRecord::getChatNo, request.getChatNo())
                .like(StringUtils.isNotBlank(request.getQuestion()), ChatRecord::getQuestion, request.getQuestion())
                .eq(Objects.nonNull(request.getFeedbackResult()), ChatRecord::getFeedbackResult, request.getFeedbackResult())
                .ge(Objects.nonNull(request.getStartTime()), ChatRecord::getCreateTime, request.getStartTime())
                .le(Objects.nonNull(request.getEndTime()), ChatRecord::getCreateTime, request.getEndTime())
                .orderByDesc(ChatRecord::getId)
        );
    }

    @Override
    public List<ChatRecord> historyListForModel(@NotNull Long modelId) {
        Long userId = AuthenticationContextHolder.getUserId();

        List<ChatRecord> list = this.list(Wrappers.<ChatRecord>lambdaQuery()
                .select(ChatRecord::getId, ChatRecord::getChatNo, ChatRecord::getQuestion)
                .eq(ChatRecord::getUserId, userId)
                .eq(ChatRecord::getModelId, modelId)
                .eq(ChatRecord::getFirst, Boolean.TRUE)
                .eq(ChatRecord::getType, ChatRecordTypeConstant.MODEL.getValue())
                .orderByDesc(ChatRecord::getCreateTime)
        );

        return list;
    }

    @Override
    public List<ChatRecord> historyListForBot() {
        Long userId = AuthenticationContextHolder.getUserId();

        List<ChatRecord> list = this.list(Wrappers.<ChatRecord>lambdaQuery()
                .select(ChatRecord::getId, ChatRecord::getChatNo, ChatRecord::getQuestion)
                .eq(ChatRecord::getUserId, userId)
                .eq(ChatRecord::getFirst, Boolean.TRUE)
                .eq(ChatRecord::getType, ChatRecordTypeConstant.BOT.getValue())
                .orderByDesc(ChatRecord::getCreateTime)
        );

        return list;
    }

    @Override
    public List<ChatRecordDetailResponse> historyDetail(@NotNull String chatNo) {
        List<ChatRecord> list = this.list(Wrappers.<ChatRecord>lambdaQuery()
                .eq(ChatRecord::getChatNo, chatNo)
                .eq(ChatRecord::getShow, Boolean.TRUE)
                .orderByAsc(ChatRecord::getCreateTime)
        );

        List<ChatRecordDetailResponse> result = Lists.newArrayList();

        list.forEach(chatRecord -> {
            ChatRecordDetailResponse detailResponse = new ChatRecordDetailResponse();
            BeanUtil.copyProperties(chatRecord, detailResponse);
            detailResponse.setWebContentJson(chatRecord.getWebContent());
            detailResponse.setFileInfoJson(chatRecord.getFileInfo());
            result.add(detailResponse);
        });

        return result;
    }

    @Override
    public void like(Long id) {
        this.update(Wrappers.<ChatRecord>lambdaUpdate()
                .set(ChatRecord::getFeedbackResult, Boolean.TRUE)
                .eq(ChatRecord::getId, id)
        );
    }

    @Override
    public void dislike(Long id, ChatFeedbackContentRequest request) {

        try {
            String feedbackContent = JSONUtil.toJsonStr(request);

            this.update(Wrappers.<ChatRecord>lambdaUpdate()
                    .set(ChatRecord::getFeedbackResult, Boolean.FALSE)
                    .set(StringUtils.isNotBlank(feedbackContent), ChatRecord::getFeedbackContent, feedbackContent)
                    .eq(ChatRecord::getId, id)
            );
        } catch (Exception e) {
            log.error("[点踩] 错误", e);
        }
    }

    @Override
    public List<ChatRecordExportModel> export(PageQueryChatRecord request) {

        List<ChatRecordExportModel> recoredList = Lists.newArrayList();

        request.setStartTime(LocalDateTime.now().minusMonths(1));
        request.setEndTime(LocalDateTime.now());
        Integer pageNo = 1;
        while (pageNo > 0) {

            Page<ChatRecord> page = new Page<>(pageNo, 1000);
            IPage<ChatRecordExportModel> recordPage = this.baseMapper.selectJoinPage(page, ChatRecordExportModel.class, new MPJLambdaWrapper<ChatRecord>()
                    .leftJoin(ChatAssistant.class, ChatAssistant::getId, ChatRecord::getModelId)
                    .leftJoin(SysUser.class, SysUser::getId, ChatRecord::getUserId)
                    .selectAll(ChatRecord.class)
                    .selectAs(ChatRecord::getAnswer, ChatRecordExportModel::getAnswerJson)
                    .selectAs(ChatRecord::getFeedbackContent, ChatRecordExportModel::getFeedbackJson)
                    .selectAs(ChatAssistant::getModelName, ChatRecordExportModel::getModelName)
                    .selectAs(SysUser::getNickName, ChatRecordExportModel::getUserNickName)
                    .selectAs(SysUser::getUsername, ChatRecordExportModel::getUsername)
                    .selectAs(SysUser::getPhone, ChatRecordExportModel::getUserPhone)

                    .like(StringUtils.isNotBlank(request.getModelName()), ChatAssistant::getModelName, request.getModelName())
                    .like(StringUtils.isNotBlank(request.getUserLoginName()), SysUser::getUsername, request.getUserLoginName())
                    .like(StringUtils.isNotBlank(request.getUserNickName()), SysUser::getNickName, request.getUserNickName())
                    .like(StringUtils.isNotBlank(request.getUserPhone()), SysUser::getPhone, request.getUserPhone())

                    .like(StringUtils.isNotBlank(request.getChatNo()), ChatRecord::getChatNo, request.getChatNo())
                    .like(StringUtils.isNotBlank(request.getQuestion()), ChatRecord::getQuestion, request.getQuestion())
                    .eq(Objects.nonNull(request.getFeedbackResult()), ChatRecord::getFeedbackResult, request.getFeedbackResult())
                    .ge(Objects.nonNull(request.getStartTime()), ChatRecord::getCreateTime, request.getStartTime())
                    .le(Objects.nonNull(request.getEndTime()), ChatRecord::getCreateTime, request.getEndTime())
                    .orderByDesc(ChatRecord::getId)
            );

            List<ChatRecordExportModel> list = recordPage.getRecords();
            if (CollUtil.isEmpty(list)) {
                pageNo = -1;
                break;
            }

            recoredList.addAll(list);
            pageNo ++;
        }

        recoredList.stream().forEach(entity -> {

            String answer = entity.getAnswerJson();
            if (StringUtils.isNotBlank(answer)) {
                try {
                    entity.setAnswer(JSON.parseObject(answer));
                } catch (Exception e) {
                    log.error("{}回答json转换失败：{}", entity.getId(), e.getMessage());
                }
            }

            String feedbackContent = entity.getFeedbackJson();
            if (StringUtils.isNotBlank(feedbackContent)) {
                ChatFeedbackContentRequest feedbackContentRequest = null;
                try {
                    feedbackContentRequest = JSON.to(ChatFeedbackContentRequest.class, feedbackContent);
                } catch (Exception e) {
                    log.error("{}反馈json转换失败：{}", entity.getId(), e.getMessage());
                }
                entity.setFeedbackContent(feedbackContentRequest);
            }

        });

        return recoredList;
    }
}
