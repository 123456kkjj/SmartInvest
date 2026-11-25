package com.grgbanking.wangdao.agent.controller;

import com.grgbanking.wangdao.base.security.AuthenticationContextHolder;
import com.grgbanking.wangdao.base.security.pojo.LoginUser;
import com.grgbanking.wangdao.domain.param.file.FileUploadResult;
import com.grgbanking.wangdao.service.system.ISysFileInfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 文件上传网关(Dify 协议兼容层)
 * <p>
 * 前端原调用 Dify 的 {@code POST /v1/files/upload}, 现由本服务实现, 保持响应契约不变:
 * <pre>
 * { id, name, size, extension, mime_type, created_by, created_at }
 * </pre>
 * 文件实体落 MinIO(默认桶 wangdao-web), 元数据落 sys_file_info, 复用既有文件服务能力。
 * 额外返回 fileUrl / preview_url 供前端预览与后续处理使用。
 * </p>
 */
@Slf4j
@RestController
@RequestMapping("/v1/files")
@RequiredArgsConstructor
public class AgentFileController {

    private final ISysFileInfoService fileInfoService;

    /**
     * 上传文件(Dify 兼容)
     *
     * @param file 表单字段名固定为 file
     * @return Dify 格式的文件信息
     */
    @PostMapping("/upload")
    public Object upload(@RequestPart("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body(errorBody("invalid_file", "上传文件为空"));
        }
        String originalName = file.getOriginalFilename();
        try {
            FileUploadResult result = fileInfoService.uploadFile(file);

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("id", result.getId());
            body.put("name", originalName);
            body.put("size", file.getSize());
            body.put("extension", FilenameUtils.getExtension(originalName));
            body.put("mime_type", file.getContentType());
            body.put("created_by", currentUserId());
            body.put("created_at", System.currentTimeMillis() / 1000);
            // 前端预览/后续链路使用(既是相对路径, 也随网关前缀可访问)
            body.put("fileUrl", result.getFileUrl());
            body.put("preview_url", result.getFileUrl());
            log.info("文件上传成功: name={}, id={}, size={}", originalName, result.getId(), file.getSize());
            return body;
        } catch (IOException e) {
            log.error("文件上传失败: name={}", originalName, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorBody("upload_failed", e.getMessage()));
        }
    }

    private String currentUserId() {
        LoginUser loginUser = AuthenticationContextHolder.getLoginUser();
        return loginUser == null ? "anonymous" : String.valueOf(loginUser.getUser().getId());
    }

    private Map<String, Object> errorBody(String code, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("code", code);
        body.put("message", message);
        return body;
    }
}
