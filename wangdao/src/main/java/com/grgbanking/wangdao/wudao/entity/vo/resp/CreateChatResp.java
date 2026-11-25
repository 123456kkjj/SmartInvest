package com.grgbanking.wangdao.wudao.entity.vo.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @company 广州广电运通智能科技有限公司
 * @ClassName CreateChatReq
 * @Description
 * @Author xiaoma
 * @Date 2025/4/30 14:34
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("创建会话响应参数")
public class CreateChatResp {

    @ApiModelProperty("会话id")
    private String conversationId;

}
