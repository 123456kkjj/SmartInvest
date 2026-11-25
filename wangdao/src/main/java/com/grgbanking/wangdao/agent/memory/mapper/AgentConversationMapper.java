package com.grgbanking.wangdao.agent.memory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.grgbanking.wangdao.agent.memory.entity.AgentConversation;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;

/**
 * 智能体聊天会话 Mapper
 */
@Mapper
public interface AgentConversationMapper extends BaseMapper<AgentConversation> {

    /** 按会话编号查询 */
    default AgentConversation selectByNo(String conversationNo) {
        return selectOne(Wrappers.<AgentConversation>lambdaQuery()
                .eq(AgentConversation::getConversationNo, conversationNo));
    }

    /** 覆盖标书正文快照 */
    default int updateSnapshot(Long id, String tenderSnapshot, String tenderHash) {
        return update(null, Wrappers.<AgentConversation>lambdaUpdate()
                .set(AgentConversation::getTenderSnapshot, tenderSnapshot)
                .set(AgentConversation::getTenderHash, tenderHash)
                .eq(AgentConversation::getId, id));
    }

    /** 刷新最后活跃时间 */
    default int touchActive(String conversationNo, LocalDateTime lastActiveTime) {
        return update(null, Wrappers.<AgentConversation>lambdaUpdate()
                .set(AgentConversation::getLastActiveTime, lastActiveTime)
                .eq(AgentConversation::getConversationNo, conversationNo));
    }

    /** 删除超过保留期的会话 */
    default int deleteExpired(LocalDateTime cutoff) {
        return delete(Wrappers.<AgentConversation>lambdaQuery()
                .lt(AgentConversation::getLastActiveTime, cutoff));
    }
}
