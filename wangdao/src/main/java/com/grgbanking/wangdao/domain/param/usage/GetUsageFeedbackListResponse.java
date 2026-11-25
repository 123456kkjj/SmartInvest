package com.grgbanking.wangdao.domain.param.usage;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
* 使用反馈表
* @TableName usage_feedback
*/
@NoArgsConstructor
@AllArgsConstructor
@Data
@ApiModel(value = "GetUsageFeedbackListResponse", description = "使用反馈查询结果")
public class GetUsageFeedbackListResponse {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("反馈类型 1-故障 2-建议 3-投诉")
    private Integer dataType;

    @ApiModelProperty("反馈内容")
    private String dataContent;

    @ApiModelProperty("反馈来源 1-pc 2-微信")
    private Integer dataSource;

    @ApiModelProperty("联系方式")
    private String contactWay;

    @ApiModelProperty("处理结果 0-未处理 1-已处理")
    private Integer handleResult;

    @ApiModelProperty("提交用户")
    private String createUser;

    @ApiModelProperty("提交时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

}
