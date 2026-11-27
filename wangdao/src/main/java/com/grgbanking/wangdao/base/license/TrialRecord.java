package com.grgbanking.wangdao.base.license;

import lombok.Data;

/**
 * 本地试用记录（trial.json）。
 */
@Data
public class TrialRecord {

    /** 首次启动时间（epoch 秒） */
    private long firstStartAt;
}
