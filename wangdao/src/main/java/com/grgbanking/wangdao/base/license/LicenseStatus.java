package com.grgbanking.wangdao.base.license;

import lombok.Data;

import java.util.List;

/**
 * 授权状态（前端激活页/拦截器使用）。
 */
@Data
public class LicenseStatus {

    /** 授权功能是否启用 */
    private boolean enabled;

    /** DISABLED（未启用）/ TRIAL（试用）/ ACTIVATED（已激活）/ EXPIRED（过期）/ INVALID（无效） */
    private String state;

    /** 当前机器码 */
    private String machineCode;

    /** 客户名称 */
    private String customer;

    /** 授权编号 */
    private String licenseId;

    /** 到期时间（epoch 秒），null 表示永久 */
    private Long expireAt;

    /** 试用剩余天数 */
    private Integer trialDaysLeft;

    /** 能力清单 */
    private List<String> capabilities;

    /** 提示信息 */
    private String message;
}
