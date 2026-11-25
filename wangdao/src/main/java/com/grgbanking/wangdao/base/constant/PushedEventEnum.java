package com.grgbanking.wangdao.base.constant;

/**
 * @author ryan
 */
public enum PushedEventEnum {
    STREAM_OUTPUT("1", "流式输出检测"),
    INPUT_CHECK("2", "输出检测"),
    END_SESSION("3", "会话结束");

    private final String code;
    private final String info;

    PushedEventEnum(String code, String info) {
        this.code = code;
        this.info = info;
    }

    public String getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }
}
