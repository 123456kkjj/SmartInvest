package com.grgbanking.wangdao.domain.param.chat;

import com.alibaba.fastjson2.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description 问答响应
 * @Author ranyao
 * @Date 2023-06-27 8:50
 */
@Data
@ApiModel("写作响应")
public class ChatWriteResponse {
    /**
     * 问答响应
     */
    @ApiModelProperty("AI-响应")
    private JSONObject response;
    /**
     * 流水号
     */
    @ApiModelProperty("业务-流水号")
    private String chatNo;
    /**
     * 数据ID
     */
    @ApiModelProperty("业务-写作记录ID")
    private Long chatId;
}
