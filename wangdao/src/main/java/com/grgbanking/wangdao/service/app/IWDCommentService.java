package com.grgbanking.wangdao.service.app;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.AppWDChatComment;
import com.grgbanking.wangdao.domain.param.app.WDChatCommentPageReq;
import com.grgbanking.wangdao.domain.param.app.WDChatCommentReq;

import java.util.List;

public interface IWDCommentService extends IService<AppWDChatComment> {

    /**
     * 新增问答反馈
     * @param req
     */
    void addComment(WDChatCommentReq req);

    /**
     * 分页查询
     * @param request
     * @return
     */
    IPage<AppWDChatComment> pageQuery(WDChatCommentPageReq request);

    /**
     * 根据消息ID 获取评价信息
     * @param messageId
     */
    AppWDChatComment getCommentDetailsByMessageId(String messageId);

    /**
     * 根据消息ID 获取评价信息
     * @param conversationId
     */
    List<AppWDChatComment> getCommentDetailsByConversationId(String conversationId);
}
