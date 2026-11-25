package com.grgbanking.wangdao.agent.model;

import lombok.Data;

import java.util.Map;

/**
 * Dify workflows/run 请求体(协议兼容)
 */
@Data
public class WorkflowsRunRequest {

    /** 应用入参 */
    private Map<String, Object> inputs;

    /** 响应模式: streaming(SSE) / blocking(JSON) */
    private String responseMode;

    /** 调用方标识(兼容字段, 网关侧不校验) */
    private String user;
}
