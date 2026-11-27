package com.grgbanking.wangdao.base.license;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 授权载荷：被私钥签名、随激活码下发的内容。
 *
 * <p>注意：载荷里只放“机器码展示值”（{@code mc}），不放原始硬件序列号；
 * 激活后的容错指纹由客户端在激活时本地保存。</p>
 */
@Data
public class LicensePayload {

    /** 载荷版本 */
    private int v = 1;

    /** 授权编号 */
    private String id;

    /** 客户名称 */
    private String cust;

    /** 机器码（与 /app/machine-code 返回值一致） */
    private String mc;

    /** 能力清单（预留：如 BASE/ADMIN） */
    private List<String> cap = new ArrayList<>();

    /** 签发时间（epoch 秒） */
    private long iat;

    /** 到期时间（epoch 秒），0 表示永久 */
    private long exp;
}
