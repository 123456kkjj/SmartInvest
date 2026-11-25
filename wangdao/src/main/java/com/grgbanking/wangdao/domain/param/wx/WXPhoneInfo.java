package com.grgbanking.wangdao.domain.param.wx;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2023-08-28 15:54
 */
@Data
public class WXPhoneInfo {
    @ApiModelProperty("用户绑定的手机号（国外手机号会有区号）")
    private String phoneNumber;

    @ApiModelProperty("没有区号的手机号")
    private String purePhoneNumber;

    @ApiModelProperty("区号")
    private String countryCode;

    @ApiModelProperty("数据水印")
    private Object watermark;
}
