package com.grgbanking.wangdao.domain.param.wx;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2023-09-25 16:03
 */
@NoArgsConstructor
@Data
public class WXSubscribeData {
    @ApiModelProperty("姓名")
    private WXSubscribeValue thing1;
    @ApiModelProperty("所属公司")
    private WXSubscribeValue thing2;
    @ApiModelProperty("审批结果")
    private WXSubscribeValue phrase3;
    @ApiModelProperty("拒绝原因")
    private WXSubscribeValue thing4;

    public WXSubscribeData(String name, String company, String auditResult, String auditRemark) {
        this.thing1 = new WXSubscribeValue(name);
        this.thing2 = new WXSubscribeValue(company);
        this.phrase3 = new WXSubscribeValue(auditResult);
        this.thing4 = new WXSubscribeValue(auditRemark);
    }
}
