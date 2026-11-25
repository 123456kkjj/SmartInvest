package com.grgbanking.wangdao.base.constant;

public enum SysConfigTypeEnum {
    SYSTEM(0, "系统参数"),
    NOT_SYSTEM(1, "非系统参数");

    private final int code;
    private final String typeName;

    SysConfigTypeEnum(int code, String typeName) {
        this.code = code;
        this.typeName = typeName;
    }

    public int getCode() {
        return code;
    }

    public String getTypeName() {
        return typeName;
    }
}
