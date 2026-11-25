package com.grgbanking.wangdao.wudao.entity.vo.req;

import cn.hutool.core.annotation.Alias;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @company 广州广电运通智能科技有限公司
 * @ClassName CreateChatReq
 * @Description
 * @Author xiaoma
 * @Date 2025/4/30 14:34
 * @Version 1.0
 */

@Data
@ApiModel("创建会话请求参数")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateChatReq {

    @ApiModelProperty(value = "用户id", required = true)
    @NotBlank(message = "用户id不能为空")
    @Alias("user_id")
    private String userId;

    @ApiModelProperty("会话名称")
    private String name;
}
