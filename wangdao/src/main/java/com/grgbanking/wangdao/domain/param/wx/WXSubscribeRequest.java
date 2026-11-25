package com.grgbanking.wangdao.domain.param.wx;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2023-09-25 16:03
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class WXSubscribeRequest {
    private String template_id;
    private String page;
    private String touser;
    private WXSubscribeData data;
    private String miniprogram_state = "formal";
    private String lang = "zh_CN";
}
