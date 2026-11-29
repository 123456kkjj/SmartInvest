package com.grgbanking.wangdao.utils;

import javax.crypto.Cipher;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.security.*;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * RSA公钥/私钥/签名工具包
 */
public class COPRSAUtils {

    public static void main(String[] args) {
        //String token = "W9a3zOMxoSxaxNQClzRy79bzFP6eWTbnyiMU8Eg0ty4WYr/9i9zLTGxhufRab7n0yaN5mRLtLItK6WUYxcnJMQ+UnPVrc416Y3rzTSMS5G5gAb+NcyKapjJn5DRznduwJlHZdSsQsR66zJXya88GVdx0RYggwxKZ6W+0Yqu3W70=";
        String token = "LgeVxZg4hzDAMeHUD/GotGMmuAF9Pnd6u+3ZtvVENfUvkf8rypeksw6drkG8bo1w5/aPcZIw94x4XVKnFN+3uUlBb596t01MyJ4kPLTrDtz4qj9uHifn4RDUapiOMaaRHBzfaL2gZJs/jt95YyZvWxu3wZj57RlK/Y9R1FffX0Qud+ZFVYeChDMB0BS6o27A4Mbh00UTGpUzNcOxd6roVCRgyupCDtNFwVHCTBIO8pJT238/on1smotyvAwA///w";
        String privateKey = "MIIBUwIBADANBgkqhkiG9w0BAQEFAASCAT0wggE5AgEAAkEAiW8yGNST3moXchHagtXqPZN2Z8VPmOcpIa7XpklPe1v+Npt0/ysF83frocs5mDlbERcJcDefDTDcaDC9uotiCwIDAQABAkATpbLau+EbxbzuUMEVPTGMdf1SXnG/oSRPLWik3AwhzVHW/ScwU/RHSDllBh1dRCCBkuWCcE9b5JypNx8rm0A5AiEA1bN7U7ba15n95PuR3n9vwzmUNkbYA+aFPGKQGKylIi8CIQCkoy1Lnyw7tF7R6Cuu47zkxHt/7E8UmfOp6wUM67uS5QIgK4L/+Wuh44RXTehrKwKHnxh6NRL3qNOnDUSEUoHUncECIFJtkEQIUXEjAUY+44AQbYZsCRknCwDZg3FTRZgOfj8xAiBWw77nAhsS4+R9HFMJ8xgEklDz50LZw88Ry74JB36SCA==";
        Map<String, Object> map = COPRSAUtils.init();
        String privateKey1 = COPRSAUtils.getPrivateKey(map);
        String s = COPRSAUtils.decryptByPrivate(token, privateKey1);
        System.out.println(s);
    }

    /**
     * 测试方法
     */
    /*public static void main(String[] args) {
        Map<String, Object> map = COPRSAUtils.init();
        String publicKey = COPRSAUtils.getPublicKey(map);
        String privateKey = COPRSAUtils.getPrivateKey(map);
        System.out.println("公钥："+publicKey);
        System.out.println("私钥："+privateKey);
        JSONObject paramJsonObj = new JSONObject();
        paramJsonObj.put("userCode","G022323");
        paramJsonObj.put("systemName","流程中33333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333心");
        paramJsonObj.put("todoType","fc");
        paramJsonObj.put("timestamp",System.currentTimeMillis());
        String str = paramJsonObj.toString()+paramJsonObj.toString()+paramJsonObj.toString();
        // 公钥加密，私钥解密
        String enStr1 = COPRSAUtils.encryptByPublic(str, publicKey);
        System.out.println("公钥加密后："+enStr1);
        String deStr1 = COPRSAUtils.decryptByPrivate(enStr1, privateKey);
        System.out.println("私钥解密后："+deStr1);
        // 私钥加密，公钥解密
       *//* String enStr2 = COPRSAUtils.encryptByPrivate(str, privateKey);
        System.out.println("私钥加密后："+enStr2);
        String deStr2 = COPRSAUtils.decryptByPublic(enStr2, publicKey);
        System.out.println("公钥解密后："+deStr2);*//*
        // 产生签名
        //String sign = sign(enStr2, privateKey);
        //System.out.println("签名:"+sign);
        // 验证签名
        //boolean status = verify(enStr2, publicKey, sign);
        //System.out.println("状态:"+status);

    }*/

    //定义加密方式
    public static final String KEY_RSA = "RSA";
    //定义公钥关键词
    public static final String KEY_RSA_PUBLICKEY = "RSAPublicKey";
    //定义私钥关键词
    public static final String KEY_RSA_PRIVATEKEY = "RSAPrivateKey";
    //定义签名算法
    private final static String KEY_RSA_SIGNATURE = "MD5withRSA";

    private static final int MAX_ENCRYPT_BLOCK = 53;
    private static final int MAX_DECRYPT_BLOCK = 64;

    private static final String privateKey = "MIIBUwIBADANBgkqhkiG9w0BAQEFAASCAT0wggE5AgEAAkEAiW8yGNST3moXchHagtXqPZN2Z8VPmOcpIa7XpklPe1v+Npt0/ysF83frocs5mDlbERcJcDefDTDcaDC9uotiCwIDAQABAkATpbLau+EbxbzuUMEVPTGMdf1SXnG/oSRPLWik3AwhzVHW/ScwU/RHSDllBh1dRCCBkuWCcE9b5JypNx8rm0A5AiEA1bN7U7ba15n95PuR3n9vwzmUNkbYA+aFPGKQGKylIi8CIQCkoy1Lnyw7tF7R6Cuu47zkxHt/7E8UmfOp6wUM67uS5QIgK4L/+Wuh44RXTehrKwKHnxh6NRL3qNOnDUSEUoHUncECIFJtkEQIUXEjAUY+44AQbYZsCRknCwDZg3FTRZgOfj8xAiBWw77nAhsS4+R9HFMJ8xgEklDz50LZw88Ry74JB36SCA==";

    /**
     * 生成公私密钥对
     */
    public static Map<String, Object> init() {
        Map<String, Object> map = new HashMap<>();
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance(KEY_RSA);
            //设置密钥对的bit数，越大越安全，但速度减慢，一般使用512或1024
            generator.initialize(512);
            KeyPair keyPair = generator.generateKeyPair();
            // 获取公钥
            RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
            // 获取私钥
            RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();
            // 将密钥对封装为Map
            map.put(KEY_RSA_PUBLICKEY, publicKey);
            map.put(KEY_RSA_PRIVATEKEY, privateKey);
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }

        return map;
    }

    /**
     * 获取Base64编码的公钥字符串
     */
    public static String getPublicKey(Map<String, Object> map) {
        String str = "";
        Key key = (Key) map.get(KEY_RSA_PUBLICKEY);
        str = encryptBase64(key.getEncoded());
        return str;
    }

    /**
     * 获取Base64编码的私钥字符串
     */
    public static String getPrivateKey(Map<String, Object> map) {
        String str = "";
        Key key = (Key) map.get(KEY_RSA_PRIVATEKEY);
        str = encryptBase64(key.getEncoded());
        return str;
    }

    /**
     * BASE64 解码
     * @param key 需要Base64解码的字符串
     * @return 字节数组
     */
    public static byte[] decryptBase64(String key) {
        return Base64.getDecoder().decode(key);
    }

    /**
     * BASE64 编码
     * @param key 需要Base64编码的字节数组
     * @return 字符串
     */
    public static String encryptBase64(byte[] key) {
        return new String(Base64.getEncoder().encode(key));
    }

    /**
     * 公钥加密
     * @param encryptingStr
     * @param publicKeyStr
     * @return
     */
    public static String encryptByPublic(String encryptingStr, String publicKeyStr){
        try {
            // 将公钥由字符串转为UTF-8格式的字节数组
            byte[] publicKeyBytes = decryptBase64(publicKeyStr);
            // 获得公钥
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(publicKeyBytes);
            // 取得待加密数据
            byte[] data = encryptingStr.getBytes("UTF-8");
            KeyFactory factory;
            factory = KeyFactory.getInstance(KEY_RSA);
            PublicKey publicKey = factory.generatePublic(keySpec);
            // 对数据加密
            Cipher cipher = Cipher.getInstance(factory.getAlgorithm());
            cipher.init(Cipher.ENCRYPT_MODE, publicKey);
            // 返回加密后由Base64编码的加密信息
            //分段加密
            int inputLen = data.length;
            int offSet = 0;
            int i = 0;
            byte[] cache;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            while (inputLen - offSet > 0) {
                if (inputLen - offSet > MAX_ENCRYPT_BLOCK) {
                    cache = cipher.doFinal(data, offSet, MAX_ENCRYPT_BLOCK);
                } else {
                    cache = cipher.doFinal(data, offSet, inputLen - offSet);
                }
                out.write(cache, 0, cache.length);
                i++;
                offSet = i * MAX_ENCRYPT_BLOCK;
            }
            byte[] decryptedData = out.toByteArray();
            out.close();
            return encryptBase64(decryptedData);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    /**
     * 私钥解密
     * @param encryptedStr
     * @return
     */
    public static String decryptByPrivate(String encryptedStr){
        return decryptByPrivate(encryptedStr, privateKey);
    }

    /**
     * 私钥解密
     * @param encryptedStr
     * @param privateKeyStr
     * @return
     */
    public static String decryptByPrivate(String encryptedStr, String privateKeyStr){
        try {
            // 对私钥解密
            byte[] privateKeyBytes = decryptBase64(privateKeyStr);
            // 获得私钥
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(privateKeyBytes);
            // 获得待解密数据
            byte[] data = decryptBase64(encryptedStr);
            KeyFactory factory = KeyFactory.getInstance(KEY_RSA);
            PrivateKey privateKey = factory.generatePrivate(keySpec);
            // 对数据解密
            Cipher cipher = Cipher.getInstance(factory.getAlgorithm());
            cipher.init(Cipher.DECRYPT_MODE, privateKey);
            // 返回UTF-8编码的解密信息
            //分段解密
            int inputLen = data.length;
            int offSet = 0;
            int i = 0;
            byte[] cache;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            while (inputLen - offSet > 0) {
                if (inputLen - offSet > MAX_DECRYPT_BLOCK) {
                    cache = cipher.doFinal(data, offSet, MAX_DECRYPT_BLOCK);
                } else {
                    cache = cipher.doFinal(data, offSet, inputLen - offSet);
                }
                out.write(cache, 0, cache.length);
                i++;
                offSet = i * MAX_DECRYPT_BLOCK;
            }
            byte[] decryptedData = out.toByteArray();
            out.close();
            return new String(decryptedData, "UTF-8");
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }


    /**
     * 用私钥对加密数据进行签名
     * @param encryptedStr
     * @param privateKey
     * @return
     */
    public static String sign(String encryptedStr, String privateKey) {
        String str = "";
        try {
            //将私钥加密数据字符串转换为字节数组
            byte[] data = encryptedStr.getBytes();
            // 解密由base64编码的私钥
            byte[] bytes = decryptBase64(privateKey);
            // 构造PKCS8EncodedKeySpec对象
            PKCS8EncodedKeySpec pkcs = new PKCS8EncodedKeySpec(bytes);
            // 指定的加密算法
            KeyFactory factory = KeyFactory.getInstance(KEY_RSA);
            // 取私钥对象
            PrivateKey key = factory.generatePrivate(pkcs);
            // 用私钥对信息生成数字签名
            Signature signature = Signature.getInstance(KEY_RSA_SIGNATURE);
            signature.initSign(key);
            signature.update(data);
            str = encryptBase64(signature.sign());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return str;
    }

    /**
     * 校验数字签名
     * @param encryptedStr
     * @param publicKey
     * @param sign
     * @return 校验成功返回true，失败返回false
     */
    public static boolean verify(String encryptedStr, String publicKey, String sign) {
        boolean flag = false;
        try {
            //将私钥加密数据字符串转换为字节数组
            byte[] data = encryptedStr.getBytes();
            // 解密由base64编码的公钥
            byte[] bytes = decryptBase64(publicKey);
            // 构造X509EncodedKeySpec对象
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(bytes);
            // 指定的加密算法
            KeyFactory factory = KeyFactory.getInstance(KEY_RSA);
            // 取公钥对象
            PublicKey key = factory.generatePublic(keySpec);
            // 用公钥验证数字签名
            Signature signature = Signature.getInstance(KEY_RSA_SIGNATURE);
            signature.initVerify(key);
            signature.update(data);
            flag = signature.verify(decryptBase64(sign));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return flag;
    }

    /*public static void main(String args[]){
        try {
            String token= COPRSAUtils.encryptTempoBI("lscong");
            System.out.println(token);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }*/

    public static String encryptTempoBI(String loginName) throws Exception {
        // public.pem tempoBI提供的token登录的公钥文件
        InputStream inputStream = COPRSAUtils.class.getResourceAsStream("/public.pem");
        SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd");
        String source = sdf.format(new Date())+loginName;
        ObjectInputStream ois = new ObjectInputStream(inputStream);
        Key key = (Key) ois.readObject();
        ois.close();
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(1, key);
        byte[] b = source.getBytes();
        byte[] b1 = cipher.doFinal(b);
        return new String(org.apache.commons.codec.binary.Base64.encodeBase64(b1), "UTF-8");
    }

}
