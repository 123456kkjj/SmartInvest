package com.grgbanking.wangdao.domain.param.usage;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@ApiModel("使用反馈保存参数")
public class SaveUsageFeedbackRequest {

    @ApiModelProperty(value = "反馈类型 1-故障 2-建议 3-投诉", required = true)
    @NotNull(message = "[反馈类型]不能为空")
    private Integer dataType;

    @ApiModelProperty(value = "反馈内容", required = true)
    @NotBlank(message = "[反馈内容]不能为空")
    private String dataContent;

    @ApiModelProperty(value = "反馈来源 1-pc 2-微信", required = true)
    @NotNull(message = "[反馈来源]不能为空")
    private Integer dataSource;

    @ApiModelProperty("联系方式")
    private String contactWay;

}
