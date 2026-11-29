package com.grgbanking.wangdao.base.license.tool;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.grgbanking.wangdao.base.license.LicenseCodec;
import com.grgbanking.wangdao.base.license.LicenseCrypto;
import com.grgbanking.wangdao.base.license.LicensePayload;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.PrivateKey;
import java.util.Arrays;

/**
 * 签发激活码（厂商侧离线使用）。
 *
 * <p>用法：{@code java -cp <classes+jackson> com...tool.LicenseGenerator <private.pem> <machineCode> [customer] [days] [licenseId]}</p>
 * <p>{@code days <= 0} 表示永久授权。</p>
 */
public final class LicenseGenerator {

    private LicenseGenerator() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("用法: LicenseGenerator <private.pem> <machineCode> [customer] [days] [licenseId]");
            System.exit(1);
        }
        String pem = new String(Files.readAllBytes(Paths.get(args[0])), StandardCharsets.UTF_8);
        PrivateKey privateKey = LicenseCrypto.readPrivateKey(pem);

        String machineCode = args[1].trim();
        String customer = args.length > 2 ? args[2] : "";
        // PowerShell 5 会将空字符串参数丢弃，导致 days 左移成 customer。
        // 脚本用 "-" 表示“客户名留空”，避免 3 天被误签成永久。
        if ("-".equals(customer)) {
            customer = "";
        }
        int days = args.length > 3 ? Integer.parseInt(args[3]) : 0;
        String licenseId = args.length > 4 ? args[4] : "LIC-" + System.currentTimeMillis();

        long now = System.currentTimeMillis() / 1000;
        LicensePayload payload = new LicensePayload();
        payload.setId(licenseId);
        payload.setCust(customer);
        payload.setMc(machineCode);
        payload.setIat(now);
        payload.setExp(days > 0 ? now + days * 86400L : 0L);
        payload.setCap(Arrays.asList("BASE"));

        String code = LicenseCodec.encode(payload, privateKey, new ObjectMapper());
        System.out.println(code);
    }
}
