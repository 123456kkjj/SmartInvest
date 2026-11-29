package com.grgbanking.wangdao.service.system.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.grgbanking.wangdao.base.config.MineruProperties;
import com.grgbanking.wangdao.base.exception.BaseException;
import com.grgbanking.wangdao.service.system.IMineruService;
import com.grgbanking.wangdao.service.system.MineruTask;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * MinerU 官方云 API 文档解析实现
 * <p>
 * 流程：申请上传链接(file-urls/batch) → PUT 上传原文件 → 轮询 extract-results/batch → 下载结果 zip 解出 Markdown/JSON。
 * 支持 PDF / Doc / Docx / Ppt / Pptx / Excel / 图片等格式，无需本地 MinerU 容器。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MineruServiceImpl implements IMineruService {

    private final MineruProperties mineruProperties;
    private final ObjectMapper objectMapper;

    private final Map<String, MineruTask> tasks = new ConcurrentHashMap<>();

    private RestTemplate restTemplate;

    @PostConstruct
    public void init() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(15000);
        factory.setReadTimeout(mineruProperties.getTimeout());
        this.restTemplate = new RestTemplate(factory);
    }

    @Override
    public String submit(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BaseException("解析文件不能为空");
        }
        if (isBlank(mineruProperties.getToken())) {
            throw new BaseException("未配置 MinerU Token，请设置环境变量 MINERU_TOKEN 后重启后端");
        }
        String fileName = Optional.ofNullable(file.getOriginalFilename()).orElse("file");
        try {
            ObjectNode body = objectMapper.createObjectNode();
            ArrayNode files = body.putArray("files");
            ObjectNode item = files.addObject();
            item.put("name", fileName);
            item.put("is_ocr", true);
            body.put("model_version", mineruProperties.getModelVersion());
            body.put("enable_formula", true);
            body.put("enable_table", true);
            body.put("language", "ch");

            JsonNode resp = postJsonWithRetry(mineruProperties.getApiUrl() + "/api/v4/file-urls/batch", body.toString());
            if (resp.path("code").asInt(-1) != 0) {
                throw new BaseException("MinerU 申请上传地址失败：" + resp.path("msg").asText("未知错误"));
            }
            JsonNode data = resp.path("data");
            String batchId = data.path("batch_id").asText("");
            JsonNode urls = data.path("file_urls");
            if (batchId.isEmpty() || !urls.isArray() || urls.size() == 0) {
                throw new BaseException("MinerU 未返回文件上传地址");
            }
            putFile(urls.get(0).asText(), file.getBytes());

            MineruTask task = new MineruTask();
            task.setBatchId(batchId);
            tasks.put(batchId, task);
            log.info("[MinerU] 解析任务已提交, file: {}, size: {}, batchId: {}", fileName, file.getSize(), batchId);
            return batchId;
        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            log.error("[MinerU] 提交解析任务失败, file: {}", fileName, e);
            throw new BaseException("MinerU 解析任务提交失败：" + e.getMessage());
        }
    }

    @Override
    public MineruTask status(String taskId) {
        MineruTask task = tasks.get(taskId);
        if (task == null) {
            throw new BaseException("解析任务不存在或已过期，请重新上传");
        }
        if (!"processing".equals(task.getStatus())) {
            return task;
        }
        try {
            JsonNode resp = getJson(mineruProperties.getApiUrl() + "/api/v4/extract-results/batch/" + taskId);
            if (resp.path("code").asInt(-1) != 0) {
                log.warn("[MinerU] 查询任务状态返回异常, batchId: {}, msg: {}", taskId, resp.path("msg").asText());
                return task;
            }
            JsonNode results = resp.path("data").path("extract_result");
            if (results.isArray() && results.size() > 0) {
                JsonNode first = results.get(0);
                String state = first.path("state").asText("");
                if ("done".equalsIgnoreCase(state)) {
                    String zipUrl = first.path("full_zip_url").asText("");
                    if (zipUrl.isEmpty()) {
                        task.setStatus("failed");
                        task.setError("解析完成但未返回结果文件");
                    } else {
                        task.setZipUrl(zipUrl);
                        task.setStatus("completed");
                    }
                    log.info("[MinerU] 解析完成, batchId: {}", taskId);
                } else if ("failed".equalsIgnoreCase(state)) {
                    task.setStatus("failed");
                    task.setError(first.path("err_msg").asText("解析失败"));
                    log.warn("[MinerU] 解析失败, batchId: {}, err: {}", taskId, task.getError());
                }
            }
        } catch (Exception e) {
            log.warn("[MinerU] 查询任务状态异常, batchId: {}", taskId, e);
        }
        return task;
    }

    @Override
    public Map<String, Object> result(String taskId) {
        MineruTask task = status(taskId);
        if ("failed".equals(task.getStatus())) {
            throw new BaseException(isBlank(task.getError()) ? "解析失败" : task.getError());
        }
        if (!"completed".equals(task.getStatus())) {
            throw new BaseException("解析尚未完成");
        }
        try {
            byte[] zip = restTemplate.getForObject(task.getZipUrl(), byte[].class);
            if (zip == null || zip.length == 0) {
                throw new BaseException("解析结果为空");
            }
            String markdown = null;
            JsonNode contentList = null;
            try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(zip))) {
                ZipEntry entry;
                while ((entry = zis.getNextEntry()) != null) {
                    if (entry.isDirectory()) {
                        continue;
                    }
                    String name = entry.getName().toLowerCase();
                    if (markdown == null && name.endsWith(".md")) {
                        markdown = readStream(zis);
                    } else if (contentList == null && name.endsWith("content_list.json")) {
                        try {
                            contentList = objectMapper.readTree(readStream(zis));
                        } catch (Exception ignore) {
                            // 单个文件解析失败不影响 Markdown
                        }
                    }
                }
            }
            Map<String, Object> results = new LinkedHashMap<>();
            results.put("md_content", markdown == null ? "" : markdown);
            results.put("content_list", contentList == null ? objectMapper.createArrayNode() : contentList);
            return java.util.Collections.<String, Object>singletonMap("results", results);
        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            log.error("[MinerU] 获取解析结果失败, batchId: {}", taskId, e);
            throw new BaseException("获取解析结果失败：" + e.getMessage());
        }
    }

    /**
     * DNS/网络抖动会导致 UnknownHostException；这里只对连接级异常做短暂重试，
     * HTTP 业务错误不重试，避免重复提交解析任务。
     */
    private JsonNode postJsonWithRetry(String url, String body) throws IOException {
        int maxAttempts = 3;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                return postJson(url, body);
            } catch (ResourceAccessException e) {
                if (attempt >= maxAttempts) {
                    throw e;
                }
                log.warn("[MinerU] 申请上传地址网络异常，第 {}/{} 次重试：{}",
                        attempt, maxAttempts - 1, e.getMessage());
                try {
                    Thread.sleep(1500L * attempt);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw new IOException("MinerU 提交被中断", interrupted);
                }
            }
        }
        throw new IOException("MinerU 申请上传地址失败");
    }

    private JsonNode postJson(String url, String body) throws IOException {
        HttpHeaders headers = authHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.POST, new HttpEntity<>(body, headers), String.class);
        return objectMapper.readTree(Objects.toString(resp.getBody(), "{}"));
    }

    private JsonNode getJson(String url) throws IOException {
        HttpHeaders headers = authHeaders();
        headers.set(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE);
        ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), String.class);
        return objectMapper.readTree(Objects.toString(resp.getBody(), "{}"));
    }

    private HttpHeaders authHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + mineruProperties.getToken());
        return headers;
    }

    /**
     * 上传文件到预签名地址：文档要求不要设置 Content-Type，这里用 HttpURLConnection 保证不携带。
     */
    private void putFile(String uploadUrl, byte[] bytes) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(uploadUrl).openConnection();
        conn.setRequestMethod("PUT");
        conn.setDoOutput(true);
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(mineruProperties.getTimeout());
        conn.setFixedLengthStreamingMode(bytes.length);
        try (OutputStream os = conn.getOutputStream()) {
            os.write(bytes);
        }
        int code = conn.getResponseCode();
        if (code < 200 || code >= 300) {
            String msg = readStream(conn.getErrorStream());
            throw new BaseException("文件上传到 MinerU 失败，状态码：" + code + "，响应：" + msg);
        }
        log.info("[MinerU] 原文件上传完成, size: {}", bytes.length);
    }

    private String readStream(InputStream in) throws IOException {
        if (in == null) {
            return "";
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int len;
        while ((len = in.read(buffer)) != -1) {
            out.write(buffer, 0, len);
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
