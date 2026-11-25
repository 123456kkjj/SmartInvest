package com.grgbanking.wangdao.service.model.impl;

import cn.hutool.http.ContentType;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpStatus;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.grgbanking.wangdao.base.config.ModelConfig;
import com.grgbanking.wangdao.base.exception.BaseException;
import com.grgbanking.wangdao.domain.param.model.GrgEmbeddingResult;
import com.grgbanking.wangdao.domain.param.model.GrgRerankResult;
import com.grgbanking.wangdao.service.model.GrgModelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author huangliwen
 * @date 2025/6/12 11:29
 * @description:
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class XinferenceGRGModelServiceImpl implements GrgModelService {



    private final ModelConfig modelConfig;


    @Override
    public GrgEmbeddingResult embedding(String modelName, List<String> input) {
        String url = modelConfig.getEmbeddingUrl();
        Map<String, Object> embeddingRequest = new HashMap<>(2);
        embeddingRequest.put("model", modelName);
        embeddingRequest.put("input", input);
        log.debug("Embedding Request:: {}", JSON.toJSONString(embeddingRequest));
        HttpResponse httpResponse = HttpUtil.createPost(url)
                //.header("Authorization", "Bearer " + modelConfig.getApiKey())
                .setConnectionTimeout(5 * 1000)
                .setReadTimeout(300 * 1000)
                .body(JSON.toJSONString(embeddingRequest), ContentType.JSON.getValue())
                .execute();
        if (httpResponse.getStatus() == HttpStatus.HTTP_OK) {
            GrgEmbeddingResult embeddingResult = JSON.parseObject(httpResponse.body(), GrgEmbeddingResult.class);
            log.debug("Embedding Result:: {}", JSON.toJSONString(embeddingResult));
            return embeddingResult;
        } else {
            log.error("Embedding Error:: {}", httpResponse.body());
            httpResponse.close();
            throw new BaseException("提取向量特征服务请求失败");
        }
    }

    @Override
    public GrgRerankResult rerank(String modelName, String query, List<String> documents) {
        String url = modelConfig.getRerankUrl();
        Map<String, Object> rerankRequest = new HashMap<>(2);
        rerankRequest.put("model", modelName);
        rerankRequest.put("query", query);
        rerankRequest.put("documents", documents);
        log.debug("Rerank Request:: {}", JSON.toJSONString(rerankRequest));
        HttpResponse httpResponse = HttpUtil.createPost(url)
                .setConnectionTimeout(5 * 1000)
                .setReadTimeout(300 * 1000)
                .body(JSON.toJSONString(rerankRequest), ContentType.JSON.getValue())
                .execute();
        if (httpResponse.getStatus() == HttpStatus.HTTP_OK) {
            GrgRerankResult rerankResult = JSON.parseObject(httpResponse.body(), GrgRerankResult.class);
            log.debug("Rerank Result:: {}", JSON.toJSONString(rerankResult));
            return rerankResult;
        } else {
            log.error("Rerank Error:: {}", httpResponse.body());
            throw new BaseException("重排序算法服务请求失败");
        }
    }


}
