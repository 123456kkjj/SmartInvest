package com.grgbanking.wangdao.domain.param.wx;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2023-08-28 15:59
 */
@Data
public class WXPhoneResponse extends WXBaseResponse {

    @ApiModelProperty("用户手机号信息")
    private WXPhoneInfo phone_info;
}
