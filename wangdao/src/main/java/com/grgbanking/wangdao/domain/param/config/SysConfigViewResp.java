package com.grgbanking.wangdao.domain.param.config;

import lombok.Data;

/**
 * @author ranyao
 */
@Data
public class SysConfigViewResp {

    private Long id;
    /** 参数编码 */
    private String paramCode;
    /** 参数值 */
    private String paramValue;
    /** 参数类型 */
    private Integer paramType;
    /** 状态 */
    private Integer status;
    /** 描述 */
    private String remark;
}
