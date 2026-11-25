package com.grgbanking.wangdao.domain.param.magileai;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @author guanmanman
 * @Date 2024-07-23
 * @Description:
 */
@Data
@ApiModel("GI智能问答模型参数")
@NoArgsConstructor
@AllArgsConstructor
public class ApiGiRequest {

    @NotBlank(message="[问题]不能为空")
    @ApiModelProperty("问题")
    private String question;

    @ApiModelProperty(value = "类型, button_id/question, 发送语句还是点击引导按钮", required = true)
    private String type = "question";

    @ApiModelProperty(value = "对话历史列表")
    private List<String> message;
}
