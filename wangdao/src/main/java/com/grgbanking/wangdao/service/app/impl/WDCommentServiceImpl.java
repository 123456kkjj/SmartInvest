package com.grgbanking.wangdao.service.app.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.grgbanking.wangdao.converter.AppWDChatCommentConverter;
import com.grgbanking.wangdao.domain.model.AppWDChatComment;
import com.grgbanking.wangdao.domain.param.app.WDChatCommentPageReq;
import com.grgbanking.wangdao.domain.param.app.WDChatCommentReq;
import com.grgbanking.wangdao.mapper.AppWDChatCommentMapper;
import com.grgbanking.wangdao.service.app.IWDCommentService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

@Service
public class WDCommentServiceImpl extends ServiceImpl<AppWDChatCommentMapper,AppWDChatComment> implements IWDCommentService {

    @Resource
    private AppWDChatCommentConverter baseConverter;
    @Override
    public void addComment(WDChatCommentReq req) {
        AppWDChatComment comment = baseConverter.saveRequestToEntity(req);
        this.baseMapper.insert(comment);
    }

    @Override
    public IPage<AppWDChatComment> pageQuery(WDChatCommentPageReq request) {
        Page<AppWDChatComment> page = new Page<>(request.getPageNo(), request.getPageSize());
        IPage<AppWDChatComment> result = this.baseMapper.selectPage(page,
                Wrappers.<AppWDChatComment>lambdaQuery()
                        .eq(Objects.nonNull(request.getScore()), AppWDChatComment::getScore, request.getScore())
                        .eq(Objects.nonNull(request.getConfigId()), AppWDChatComment::getConfigId, request.getConfigId())
                        .eq(Objects.nonNull(request.getCommentType()), AppWDChatComment::getCommentType, request.getCommentType())
                        .eq(Objects.nonNull(request.getLabel()), AppWDChatComment::getLabel, request.getLabel())
                        .ge(Objects.nonNull(request.getStartTime()), AppWDChatComment::getCreateTime, request.getStartTime())
                        .le(Objects.nonNull(request.getEndTime()), AppWDChatComment::getCreateTime, request.getEndTime())
                        .orderByDesc(AppWDChatComment::getCreateTime)
        );
        return result;
    }

    @Override
    public AppWDChatComment getCommentDetailsByMessageId(String messageId) {
        return this.baseMapper.selectOne(
                Wrappers.<AppWDChatComment>lambdaQuery()
                        .eq(AppWDChatComment::getMessageId, messageId)
        );
    }

    @Override
    public List<AppWDChatComment> getCommentDetailsByConversationId(String conversationId) {
        return this.baseMapper.selectList(
                Wrappers.<AppWDChatComment>lambdaQuery()
                        .eq(AppWDChatComment::getConversationId, conversationId)
        );
    }
}
