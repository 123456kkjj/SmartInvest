package com.grgbanking.wangdao.agent.memory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 智能体聊天消息
 */
@TableName("agent_message")
@Data
@EqualsAndHashCode(callSuper = true)
public class AgentMessage extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String ROLE_USER = "user";
    public static final String ROLE_ASSISTANT = "assistant";

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 会话编号 */
    private String conversationNo;

    /** 角色: user / assistant */
    private String role;

    /** 消息内容 */
    private String content;

    /** 会话内顺序(从 1 递增) */
    private Integer msgOrder;
}
