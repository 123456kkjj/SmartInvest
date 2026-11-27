package com.grgbanking.wangdao.base.license;

import lombok.Data;

/**
 * 激活请求。
 */
@Data
public class LicenseActivateRequest {

    /** 激活码 */
    private String code;
}
