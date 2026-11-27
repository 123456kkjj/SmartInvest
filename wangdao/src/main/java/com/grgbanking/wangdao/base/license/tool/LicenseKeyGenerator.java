package com.grgbanking.wangdao.base.license.tool;

import com.grgbanking.wangdao.base.license.LicenseCrypto;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyPair;

/**
 * 生成 RSA-2048 密钥对（仅厂商本机使用一次）。
 *
 * <p>公钥随安装包内置（{@code resources/license/license-public.pem}）；
 * 私钥仅保存在厂商本机，<b>严禁提交到版本库</b>。</p>
 *
 * <p>用法：{@code java -cp target/classes com.grgbanking.wangdao.base.license.tool.LicenseKeyGenerator <输出目录>}</p>
 */
public final class LicenseKeyGenerator {

    private LicenseKeyGenerator() {
    }

    public static void main(String[] args) throws Exception {
        Path out = Paths.get(args.length > 0 ? args[0] : ".");
        Files.createDirectories(out);
        KeyPair keyPair = LicenseCrypto.generateKeyPair();
        Path privateFile = out.resolve("license-private.pem");
        Path publicFile = out.resolve("license-public.pem");
        Files.write(privateFile, LicenseCrypto.toPrivatePem(keyPair.getPrivate()).getBytes(StandardCharsets.UTF_8));
        Files.write(publicFile, LicenseCrypto.toPublicPem(keyPair.getPublic()).getBytes(StandardCharsets.UTF_8));
        System.out.println("私钥（严禁入库）: " + privateFile.toAbsolutePath());
        System.out.println("公钥（随包内置）: " + publicFile.toAbsolutePath());
    }
}
