package com.grgbanking.wangdao.utils;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.crypto.Mode;
import cn.hutool.crypto.Padding;
import cn.hutool.crypto.symmetric.AES;
import lombok.extern.slf4j.Slf4j;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2023-08-14 15:12
 */
@Slf4j
public class AESUtils {

    public static final String DEFAULT_KEY = "1234567890123456";

    private AESUtils() {
        //构造器
    }

    /**
     * 对明文加密
     *
     * @param content 明文
     * @param key     密钥
     * @return
     */
    public static String encrypt(String content, String key) {
        //加密为16进制表示
        return getAes(key).encryptHex(content);
    }

    /**
     * 对密文解密
     *
     * @param encryptContent 密文
     * @param key            密钥
     * @return
     */
    public static String decrypt(String encryptContent, String key) {
        // 解密为字符串
        try {
            return getAes(key).decryptStr(encryptContent, CharsetUtil.CHARSET_UTF_8);
        } catch (Exception e) {
            log.error("AES解密错误： content:{}, key:{}", encryptContent, key, e);
        }
        return null;
    }

    private static AES getAes(String key) {
        Assert.isTrue((key != null && key.length() == 16), "密钥长度需为16位");
        //构建
        return new AES(Mode.ECB, Padding.PKCS5Padding, key.getBytes());
    }

    public static void main(String[] args) {
        String ds = encrypt("Abc123", "1234567890123456");
        System.out.println(ds);
        System.out.println(decrypt(ds, "1234567890123456"));
    }
}
