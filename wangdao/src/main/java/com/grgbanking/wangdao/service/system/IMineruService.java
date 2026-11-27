package com.grgbanking.wangdao.service.system;

import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * MinerU 官方云 API 文档解析
 */
public interface IMineruService {

    /**
     * 提交解析任务，返回任务 id
     */
    String submit(MultipartFile file);

    /**
     * 查询任务状态
     */
    MineruTask status(String taskId);

    /**
     * 获取解析结果：{results: {md_content, content_list}}
     */
    Map<String, Object> result(String taskId);
}
