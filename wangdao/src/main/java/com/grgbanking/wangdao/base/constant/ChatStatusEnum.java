package com.grgbanking.wangdao.base.constant;

/**
 * @author ryan
 */
public enum ChatStatusEnum {
    QUESTION(0, "问题"), ANSWER(1, "回答");

    private final int code;
    private final String info;

    ChatStatusEnum(int code, String info) {
        this.code = code;
        this.info = info;
    }

    public int getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }
}
