package com.grgbanking.wangdao.wudao.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.wudao.entity.vo.req.CommentAddReq;
import com.grgbanking.wangdao.wudao.model.WdCommentInfoPO;

/**
 *
 */
public interface WdCommentInfoService extends IService<WdCommentInfoPO> {


    /**
     * 添加评论
     * @param req
     */
    void addComment(CommentAddReq req);
}
