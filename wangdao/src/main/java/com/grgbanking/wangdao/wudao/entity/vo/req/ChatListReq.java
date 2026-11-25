package com.grgbanking.wangdao.wudao.entity.vo.req;

import cn.hutool.core.annotation.Alias;
import com.grgbanking.wangdao.base.entity.PageQueryModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @company 广州广电运通智能科技有限公司
 * @ClassName ChatListReq
 * @Description
 * @Author xiaoma
 * @Date 2025/4/30 15:37
 * @Version 1.0
 */

@Data
@ApiModel("会话列表请求参数")
public class ChatListReq extends PageQueryModel {

    @ApiModelProperty(value = "用户id", required = true)
    @NotBlank(message = "用户id不能为空")
    @Alias("user_id")
    private String userId; // 用户id


}
