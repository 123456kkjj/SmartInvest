package com.grgbanking.wangdao.base.license;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Base64;

/**
 * 激活码编解码：{@code base64url(payloadJson) + "." + base64url(signature)}。
 */
public final class LicenseCodec {

    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();

    private LicenseCodec() {
    }

    public static String encode(LicensePayload payload, PrivateKey privateKey, ObjectMapper mapper) throws Exception {
        byte[] json = mapper.writeValueAsBytes(payload);
        byte[] sign = LicenseCrypto.sign(json, privateKey);
        return ENCODER.encodeToString(json) + "." + ENCODER.encodeToString(sign);
    }

    public static LicensePayload decode(String code, PublicKey publicKey, ObjectMapper mapper) {
        if (code == null || code.trim().isEmpty()) {
            throw new LicenseException("激活码为空");
        }
        String[] parts = code.trim().split("\\.");
        if (parts.length != 2) {
            throw new LicenseException("激活码格式不正确");
        }
        byte[] json;
        byte[] sign;
        try {
            json = DECODER.decode(parts[0]);
            sign = DECODER.decode(parts[1]);
        } catch (IllegalArgumentException e) {
            throw new LicenseException("激活码编码不正确");
        }
        if (!LicenseCrypto.verify(json, sign, publicKey)) {
            throw new LicenseException("激活码签名校验失败");
        }
        try {
            return mapper.readValue(json, LicensePayload.class);
        } catch (Exception e) {
            throw new LicenseException("激活码内容解析失败");
        }
    }
}
