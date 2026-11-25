package com.grgbanking.wangdao.agent.memory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.grgbanking.wangdao.agent.memory.entity.AgentMessage;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Objects;

/**
 * 智能体聊天消息 Mapper
 */
@Mapper
public interface AgentMessageMapper extends BaseMapper<AgentMessage> {

    /**
     * 查询最近 N 条消息(按顺序倒序取出, 由调用方按时间正序还原)
     */
    default List<AgentMessage> selectRecent(String conversationNo, int limit) {
        if (limit <= 0) {
            return java.util.Collections.emptyList();
        }
        return selectList(Wrappers.<AgentMessage>lambdaQuery()
                .eq(AgentMessage::getConversationNo, conversationNo)
                .orderByDesc(AgentMessage::getMsgOrder)
                .last("LIMIT " + limit));
    }

    /** 会话内当前最大顺序号(无消息返回 0) */
    default int selectMaxOrder(String conversationNo) {
        AgentMessage last = selectOne(Wrappers.<AgentMessage>lambdaQuery()
                .eq(AgentMessage::getConversationNo, conversationNo)
                .orderByDesc(AgentMessage::getMsgOrder)
                .last("LIMIT 1"));
        return Objects.isNull(last) || Objects.isNull(last.getMsgOrder()) ? 0 : last.getMsgOrder();
    }

    /** 删除会话下的全部消息 */
    default int deleteByNo(String conversationNo) {
        return delete(Wrappers.<AgentMessage>lambdaQuery()
                .eq(AgentMessage::getConversationNo, conversationNo));
    }
}
