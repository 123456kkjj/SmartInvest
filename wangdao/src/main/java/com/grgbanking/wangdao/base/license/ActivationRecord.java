package com.grgbanking.wangdao.base.license;

import lombok.Data;

import java.util.Map;

/**
 * 本地激活记录（license.json）。
 */
@Data
public class ActivationRecord {

    /** 激活码原文（含签名，便于重新验签） */
    private String code;

    /** 激活时间（epoch 秒） */
    private long activatedAt;

    /** 激活时保存的因子指纹快照，用于后续容错比对 */
    private Map<String, String> factorHashes;
}
