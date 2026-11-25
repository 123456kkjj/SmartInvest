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
@ApiModel("问答响应")
public class ChatQuestionResponse {
    /**
     * 问答响应
     */
    @ApiModelProperty("问答")
    private JSONObject answer;

    /**
     * 流水号
     */
    @ApiModelProperty("流水号")
    private String chatNo;

    /**
     * 敏感信息
     */
    @ApiModelProperty("敏感信息")
    private String sensitive;

    /**
     * 数据ID
     */
    @ApiModelProperty("数据ID")
    private Long dataId;
}
