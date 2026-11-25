package com.grgbanking.wangdao.domain.param.chat;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author lijiheng
 */
@Data
@ApiModel("问答文档响应")
public class GetArticleResponse {

    @ApiModelProperty("问答文档主键")
    private Long id;

    @ApiModelProperty("助手主键")
    private Long modelId;

    @ApiModelProperty("业务-问答记录ID")
    private Long chatId;

    @ApiModelProperty("业务-流水号")
    private String chatNo;

    @ApiModelProperty(value = "标题")
    private String title;

    @ApiModelProperty(value = "摘要")
    private String summary;

    @ApiModelProperty("问答文档内容")
    private Object response;

}
