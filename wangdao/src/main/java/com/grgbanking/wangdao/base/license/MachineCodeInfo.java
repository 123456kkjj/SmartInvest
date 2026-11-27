package com.grgbanking.wangdao.base.license;

import lombok.Data;

import java.util.Map;

/**
 * 机器码采集结果（POC 用）。
 *
 * <p>注意：{@code factors} 为原始硬件序列号，仅用于 POC 本地验证；
 * 正式对外接口应只返回 {@code machineCode}，不得把原始序列号暴露给前端。</p>
 */
@Data
public class MachineCodeInfo {

    /** 对外展示的机器码（激活码绑定用） */
    private String machineCode;

    /** 操作系统名称 */
    private String platform;

    /** 原始硬件因子（调试用，正式版不下发） */
    private Map<String, String> factors;

    /** 各因子指纹（SHA-256 前 16 位，用于容错比对） */
    private Map<String, String> factorHashes;
}
