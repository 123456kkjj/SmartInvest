package com.grgbanking.wangdao.wudao.entity.dto;


import cn.hutool.core.annotation.Alias;
import lombok.Data;

@Data
public class AnswerDto {

    @Alias("conversational_id")
    private String converstationId;

    @Alias("message_id")
    private String messageId;

    @Alias("task_id")
    private String taskId;

    @Alias("created_at")
    private String createdAt;

    private String answer;

    private String metadata;

    private String reasoningContent;
}
