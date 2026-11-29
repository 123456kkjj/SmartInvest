package com.grgbanking.wangdao.domain.param.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * @author wuzefan
 * @date 2026-09-08
 * @describe 知识库文档索引状态
 */
@Getter
@AllArgsConstructor
public enum KbIndexStatusEnum {

    /**
     * 排队中
     */
    WAITING(0, "排队中"),
    /**
     * 解析中
     */
    PARSING(1, "解析中"),
    /**
     * 已完成
     */
    COMPLETED(2, "已完成"),
    /**
     * 失败
     */
    FAILED(3, "失败"),
    /**
     * 未索引（个人版本地文件尚未建立向量索引）
     */
    UNINDEXED(4, "未索引");

    private final Integer status;
    private final String text;

    public boolean equalsValue(Integer value) {
        return value != null && value.equals(this.status);
    }

    public static String textOf(Integer status) {
        return Arrays.stream(values())
                .filter(constant -> constant.equalsValue(status))
                .findFirst().map(KbIndexStatusEnum::getText).orElse("");
    }

    /**
     * Dify indexing_status 映射为本地状态
     */
    public static KbIndexStatusEnum fromDifyStatus(String difyStatus) {
        if (difyStatus == null) {
            return WAITING;
        }
        switch (difyStatus) {
            case "completed":
                return COMPLETED;
            case "error":
                return FAILED;
            case "waiting":
                return WAITING;
            default:
                return PARSING;
        }
    }
}
