package com.grgbanking.wangdao.wudao.entity.vo.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @company 广州广电运通智能科技有限公司
 * @ClassName RecommendQuestionReq
 * @Description
 * @Author xiaoma
 * @Date 2025/5/19 11:11
 * @Version 1.0
 */
@Data
@ApiModel("推荐问题请求参数")
public class RecommendQuestionReq {

    @ApiModelProperty("应用ID")
//    @NotBlank(message = "应用ID不能为空")
    private String appid;

    @ApiModelProperty(value = "问题", required = true)
    @NotBlank(message = "问题不能为空")
    private String question;

    @ApiModelProperty(value = "消息id", required = true)
    @NotBlank(message = "消息id不能为空")
    private String messageId;

    @ApiModelProperty(value = "用户id", required = true)
    @NotBlank(message = "用户id不能为空")
    private String userId;
}
