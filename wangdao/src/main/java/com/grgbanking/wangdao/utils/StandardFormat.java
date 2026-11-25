package com.grgbanking.wangdao.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;

/**
 * @Author: zhangguoxing
 * @Description: 大模型流式返回标准格式
 * @Date: 18/6/2024 下午 4:05
 */
public class StandardFormat {
    public static String answerBuild (String contentStr){
        JSONObject jsonObject = new JSONObject();
        JSONArray response = new JSONArray();
        JSONObject content = new JSONObject();
        content.put("type", "str");
        content.put("content", contentStr);
        content.put("no", null);
        response.add(content);
        jsonObject.put("quote", null);
        jsonObject.put("response", response);
        jsonObject.put("nodes", null);
        jsonObject.put("recommend_questions", null);
        jsonObject.put("summary", null);
        return JSON.toJSONString(jsonObject, SerializerFeature.WriteMapNullValue);
    }
}
