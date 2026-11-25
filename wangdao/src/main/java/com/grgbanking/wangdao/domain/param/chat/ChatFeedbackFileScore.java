package com.grgbanking.wangdao.domain.param.chat;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description 文件评分
 * @Author ranyao
 * @Date 2023-06-27 8:50
 */
@Data
@ApiModel("文件评分")
public class ChatFeedbackFileScore {

    @ApiModelProperty("文件名")
    private String name;
    
    @ApiModelProperty("文件链接")
    private String url;

    @ApiModelProperty("评分")
    private Integer score;
}
