package com.grgbanking.wangdao.agent.memory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 智能体聊天会话
 * <p>会话边界 = 用户 + 标书文档, 标书正文以快照形式托管, 后续轮直接复用。</p>
 */
@TableName("agent_conversation")
@Data
@EqualsAndHashCode(callSuper = true)
public class AgentConversation extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 会话编号(对前端即 conversation_id) */
    private String conversationNo;

    /** 调用方用户标识 */
    private String userId;

    /** 绑定的标书文档ID */
    private String docId;

    /** 标书正文快照 */
    private String tenderSnapshot;

    /** 标书正文MD5, 用于判断快照是否需要覆盖 */
    private String tenderHash;

    /** 最后活跃时间(清理依据) */
    private LocalDateTime lastActiveTime;
}
