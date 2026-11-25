package com.grgbanking.wangdao.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.bouncycastle.util.encoders.Hex;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.List;

/**
 * @Description VIE相关操作
 * @Author ranyao
 * @Date 2024-04-07 14:16
 */
@Slf4j
public class VIEUtils {

    private static final String MAC_NAME= "HmacSHA1";

    /**
     * 获取请求头签名
     * @return md5加密的签名内容
     */
    public static String getUserSign(String requestId, String requestTime, String accessSecret){
        String toBeSigned = requestId + ":" + requestTime;
        String validateSignature = null;
        try {
            Mac mac = Mac.getInstance(MAC_NAME);
            SecretKeySpec secretKeySpec = new SecretKeySpec(accessSecret.getBytes(), MAC_NAME);
            mac.init(secretKeySpec);
            byte[] s = mac.doFinal(toBeSigned.getBytes());
            // Hex编码
            validateSignature = new String(Hex.encode(s));
        } catch (Exception e) {
            log.error("生成签名失败：[{}:{}]", requestId, requestTime);
        }

        return validateSignature;
    }

}
