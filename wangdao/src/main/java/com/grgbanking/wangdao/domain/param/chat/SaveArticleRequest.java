package com.grgbanking.wangdao.domain.param.chat;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author lijiheng
 * @Date 2023-12-20 15:00
 */
@Data
@ApiModel("文章写作保存参数")
public class SaveArticleRequest {

    @ApiModelProperty(value = "助手主键")
    private Long modelId;

    @ApiModelProperty(value = "写作记录id")
    private Long chatId;

    @NotBlank(message = "[流水号] 不能为空")
    @ApiModelProperty(value = "流水号", required = true)
    private String chatNo;

    @ApiModelProperty(value = "标题")
    private String title;

    @ApiModelProperty(value = "摘要")
    private String summary;

    @NotBlank(message = "[文章内容] 不能为空")
    @ApiModelProperty(value = "文章内容", required = true)
    private String content;
}
