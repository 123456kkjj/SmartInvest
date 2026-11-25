package com.grgbanking.wangdao.base.constant;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Optional;

/**
 * @author zting5
 * @description 审核状态
 * @date 2023/8/30 9:37
 * @since
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum AuditStatusConstant {

    AUDIT_PENDING(0, "待审核"),
    AUDIT_PASS(1, "审核通过"),
    AUDIT_NO_PASS(2, "审核不通过");

    private final int code;
    private final String desc;

    public static Optional<AuditStatusConstant> valueOf(int code) {
        return Arrays.stream(values())
                .filter(legNo -> legNo.code == code)
                .findFirst();
    }

    public boolean equalsCode(Integer code){
        if (code == null) {
            return false;
        }
        return code.equals(this.code);
    }
}