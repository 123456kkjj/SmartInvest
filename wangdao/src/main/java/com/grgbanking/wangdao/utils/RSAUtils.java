package com.grgbanking.wangdao.utils;

import cn.hutool.core.util.HexUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.asymmetric.KeyType;
import cn.hutool.crypto.asymmetric.RSA;
import lombok.extern.slf4j.Slf4j;

import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * @author: Kris
 * @date 2022/8/8 9:17
 */
@Slf4j
public class RSAUtils {

    /**
     * 类型
     */
    public static final String ENCRYPT_TYPE = "RSA";

    /**
     * 获取公钥的key
     */
    private static final String PUBLIC_KEY = "RSAPublicKey";

    /**
     * 获取私钥的key
     */
    private static final String PRIVATE_KEY = "RSAPrivateKey";

    private static Map<String, String> rsaMap;

    //生成RSA，并存放
    static {
        rsaMap = RSAUtils.generateKeyPair();
    }

    public static void main(String[] args) {

        //String RSAPublicKey = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDERFiptQUCdpcIpDn+62mZJqlwXu1mztJ2Mh7nkEjA9BDD/l8bkRhMrKraWXZsrycsLMUAAPWXRx2q4qkIAvDQ9n9t2BW6P0WPTiUGvkVLBdtqfYFOc9qhoQoKttAJ/5eSlArxneGJgt6l2TD60OPZ90w0xl1WLoLEvU5maXGelQIDAQAB";//getPublicKey();
        String RSAPublicKey = getPublicKey();
        String RSAPrivateKey = getPrivateKey();

        System.out.println(RSAPublicKey);
        System.out.println("**************************");
        System.out.println(RSAPrivateKey);
        System.out.println("##########################");
        String content = "Abc123";

        String encrypt = RSAUtils.encrypt(content, RSAPublicKey);
        System.out.println(encrypt);
        String decrypt = RSAUtils.decrypt(encrypt, RSAPrivateKey);
        System.out.println(decrypt);

    }

    public static String getPublicKey(){
        String rsaPublicKey = rsaMap.get(PUBLIC_KEY);
        return rsaPublicKey;
    }

    public static String getPrivateKey(){
        String rsaPrivateKey = rsaMap.get(PRIVATE_KEY);

        return rsaPrivateKey;
    }

    public static Map<String, String> generateKeyPair() {
        try {
            KeyPair pair = SecureUtil.generateKeyPair(ENCRYPT_TYPE);
            PrivateKey privateKey = pair.getPrivate();
            PublicKey publicKey = pair.getPublic();
            // 获取 公钥和私钥 的 编码格式（通过该 编码格式 可以反过来 生成公钥和私钥对象）
            byte[] pubEncBytes = publicKey.getEncoded();
            byte[] priEncBytes = privateKey.getEncoded();

            // 把 公钥和私钥 的 编码格式 转换为 Base64文本 方便保存
            String pubEncBase64 = HexUtil.encodeHexStr(pubEncBytes);//Base64.getEncoder().encodeToString(pubEncBytes);
            String priEncBase64 = HexUtil.encodeHexStr(priEncBytes);//Base64.getEncoder().encodeToString(priEncBytes);

            Map<String, String> map = new HashMap<String, String>(2);
            map.put(PUBLIC_KEY, pubEncBase64);
            map.put(PRIVATE_KEY, priEncBase64);

            return map;
        } catch (Exception e) {
            log.error("初始化公钥私钥失败", e);
        }
        return null;
    }

    /**
     * 公钥加密
     *
     * @param content   要加密的内容
     * @param publicKey 公钥
     */
    public static String encrypt(String content, String publicKey) {
        try {
            RSA rsa = new RSA(null, publicKey);
            return rsa.encryptBcd(content, KeyType.PublicKey);
        } catch (Exception e) {
            log.error("RSA公钥加密错误： content:{}, publicKey:{}", content, publicKey, e);
        }
        return null;
    }

    /**
     * 私钥解密
     *
     * @param content    要解密的内容
     * @param privateKey 私钥
     */
    public static String decrypt(String content, String privateKey) {
        try {
            RSA rsa = new RSA(privateKey, null);
            return rsa.decryptStr(content, KeyType.PrivateKey);
        } catch (Exception e) {
            log.error("RSA私钥解密错误： content:{}, privateKey:{}", content, privateKey, e);
        }
        return null;
    }
}
