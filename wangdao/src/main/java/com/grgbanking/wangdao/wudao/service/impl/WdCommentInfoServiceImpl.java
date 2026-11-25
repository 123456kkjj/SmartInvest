package com.grgbanking.wangdao.wudao.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.grgbanking.wangdao.base.exception.BaseException;
import com.grgbanking.wangdao.wudao.entity.vo.req.CommentAddReq;
import com.grgbanking.wangdao.wudao.enums.CommentTypeEnum;
import com.grgbanking.wangdao.wudao.mapper.WdChatInfoMapper;
import com.grgbanking.wangdao.wudao.mapper.WdCommentInfoMapper;
import com.grgbanking.wangdao.wudao.model.WdChatInfoPO;
import com.grgbanking.wangdao.wudao.model.WdCommentInfoPO;
import com.grgbanking.wangdao.wudao.service.WdCommentInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 *
 */
@Service
@Slf4j
public class WdCommentInfoServiceImpl extends ServiceImpl<WdCommentInfoMapper, WdCommentInfoPO>
    implements WdCommentInfoService {


    @Resource
    private WdChatInfoMapper wdChatInfoMapper;



    /**
     * 添加评论
     * @param req
     */
    @Override
    public void addComment(CommentAddReq req) {
        //查询消息是否存在
        LambdaQueryWrapper<WdChatInfoPO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WdChatInfoPO::getMessageId, req.getMessageId());
        WdChatInfoPO wdChatInfoPO = wdChatInfoMapper.selectOne(queryWrapper);
        if (ObjUtil.isNull(wdChatInfoPO)) {
            log.error("消息不存在, messageId: {}", req.getMessageId());
            throw new BaseException("消息不存在");
        }
        //更新消息
        wdChatInfoPO.setCommentType(req.getCommentType());
        int i = wdChatInfoMapper.updateById(wdChatInfoPO);
        if (i!= 1) {
            log.error("更新消息失败, messageId: {}", req.getMessageId());
            throw new BaseException("更新消息失败");
        }
        //添加评论
        if (CommentTypeEnum.DISLIKE.getCode().equals(req.getCommentType())) {
            WdCommentInfoPO wdCommentInfoPO = BeanUtil.copyProperties(req, WdCommentInfoPO.class);
            boolean save = this.save(wdCommentInfoPO);
            if (!save) {
                throw new BaseException("添加评论失败");
            }
        }
    }
}




