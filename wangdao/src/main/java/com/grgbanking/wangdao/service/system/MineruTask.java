package com.grgbanking.wangdao.service.system;

import lombok.Data;

/**
 * MinerU 解析任务（内存态）
 */
@Data
public class MineruTask {

    /**
     * MinerU 批量任务 id
     */
    private String batchId;

    /**
     * processing / completed / failed
     */
    private String status = "processing";

    /**
     * 解析结果压缩包下载地址
     */
    private String zipUrl;

    /**
     * 失败原因
     */
    private String error;
}
