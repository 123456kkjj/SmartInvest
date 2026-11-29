package com.grgbanking.wangdao.base.storage;

import com.amazonaws.services.s3.model.Bucket;
import com.amazonaws.services.s3.model.CreateBucketRequest;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.S3Object;
import com.grgbanking.wangdao.base.config.MinioPropertiesConfig;
import com.grgbanking.wangdao.base.exception.BaseException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * 本地磁盘文件存储。
 * <p>
 * 用本地目录替代 MinIO/S3，对外仍然保留“桶 + key”的语义和 /api/minio/** 预览地址，
 * 因此调用方和前端不需要改动。
 * </p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LocalFileStorage {

    private final MinioPropertiesConfig properties;

    /** 文件根目录 */
    private Path root;

    @PostConstruct
    public void init() {
        String configured = properties.getLocalPath();
        if (configured == null || configured.trim().isEmpty()) {
            String localAppData = System.getenv("LOCALAPPDATA");
            if (localAppData != null && !localAppData.trim().isEmpty()) {
                configured = Paths.get(localAppData, "XingeSingle", "files").toString();
            } else {
                configured = Paths.get(System.getProperty("user.home"), "XingeSingle", "files").toString();
            }
        }
        root = Paths.get(configured).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
            log.info("[storage] 使用本地文件存储，根目录: {}", root);
        } catch (IOException e) {
            throw new IllegalStateException("无法创建本地文件存储目录: " + root, e);
        }
    }

    /**
     * 供 getFileFullUrl 等拼接使用的外部访问前缀（走 /api/minio 预览代理）。
     */
    public String publicBase() {
        String base = System.getProperty("app.storage.public-base", "");
        if (base != null && !base.trim().isEmpty()) {
            return base;
        }
        return "http://127.0.0.1:8082/api/minio";
    }

    public List<Bucket> listBuckets() {
        List<Bucket> buckets = new ArrayList<>();
        try (Stream<Path> stream = Files.list(root)) {
            stream.filter(Files::isDirectory)
                    .forEach(p -> buckets.add(new Bucket(p.getFileName().toString())));
        } catch (IOException e) {
            log.warn("[storage] 列出桶失败", e);
        }
        return buckets;
    }

    public boolean doesBucketExistV2(String bucket) {
        return Files.isDirectory(bucketPath(bucket));
    }

    public void createBucket(CreateBucketRequest request) {
        createBucket(request.getBucketName());
    }

    public void createBucket(String bucket) {
        try {
            Files.createDirectories(bucketPath(bucket));
        } catch (IOException e) {
            throw new BaseException("创建存储目录失败: " + bucket, e);
        }
    }

    /** 本地存储不需要桶策略，保留空实现以兼容原调用。 */
    public void setBucketPolicy(String bucket, String policy) {
        // no-op
    }

    public void deleteBucket(String bucket) {
        Path path = bucketPath(bucket);
        try (Stream<Path> stream = Files.list(path)) {
            if (stream.findAny().isPresent()) {
                throw new BaseException("桶非空，无法删除: " + bucket);
            }
        } catch (IOException e) {
            throw new BaseException("删除桶失败: " + bucket, e);
        }
        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            throw new BaseException("删除桶失败: " + bucket, e);
        }
    }

    public void putObject(String bucket, String key, InputStream in, ObjectMetadata metadata) {
        Path target = objectPath(bucket, key);
        try {
            Files.createDirectories(target.getParent());
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            String contentType = metadata == null ? null : metadata.getContentType();
            writeContentType(target, contentType);
        } catch (IOException e) {
            throw new BaseException("保存文件失败: " + key, e);
        }
    }

    public S3Object getObject(String bucket, String key) {
        Path target = objectPath(bucket, key);
        if (!Files.isRegularFile(target)) {
            throw new BaseException("文件不存在: " + key);
        }
        try {
            S3Object object = new S3Object();
            object.setBucketName(bucket);
            object.setKey(key);
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(readContentType(target));
            metadata.setContentLength(Files.size(target));
            object.setObjectMetadata(metadata);
            object.setObjectContent(Files.newInputStream(target));
            return object;
        } catch (IOException e) {
            throw new BaseException("读取文件失败: " + key, e);
        }
    }

    public boolean doesObjectExist(String bucket, String key) {
        return Files.isRegularFile(objectPath(bucket, key));
    }

    public void deleteObject(String bucket, String key) {
        Path target = objectPath(bucket, key);
        try {
            Files.deleteIfExists(target);
            Files.deleteIfExists(metaPath(target));
        } catch (IOException e) {
            throw new BaseException("删除文件失败: " + key, e);
        }
    }

    private Path bucketPath(String bucket) {
        Path path = root.resolve(bucket).normalize();
        ensureInsideRoot(path);
        return path;
    }

    private Path objectPath(String bucket, String key) {
        Path path = bucketPath(bucket).resolve(key).normalize();
        ensureInsideRoot(path);
        return path;
    }

    private void ensureInsideRoot(Path path) {
        if (!path.startsWith(root)) {
            throw new BaseException("非法的文件路径");
        }
    }

    private Path metaPath(Path object) {
        return object.resolveSibling(object.getFileName().toString() + ".meta");
    }

    private void writeContentType(Path object, String contentType) throws IOException {
        if (contentType == null || contentType.trim().isEmpty()) {
            return;
        }
        Files.write(metaPath(object), contentType.getBytes(StandardCharsets.UTF_8));
    }

    private String readContentType(Path object) {
        Path meta = metaPath(object);
        try {
            if (Files.isRegularFile(meta)) {
                String contentType = new String(Files.readAllBytes(meta), StandardCharsets.UTF_8).trim();
                if (contentType.startsWith("\uFEFF")) {
                    contentType = contentType.substring(1).trim();
                }
                if (isValidContentType(contentType)) {
                    return contentType;
                }
            }
            String probed = Files.probeContentType(object);
            return probed == null ? "application/octet-stream" : probed;
        } catch (IOException e) {
            return "application/octet-stream";
        }
    }

    private boolean isValidContentType(String contentType) {
        if (contentType == null || contentType.isEmpty()) {
            return false;
        }
        try {
            org.springframework.http.MediaType.parseMediaType(contentType);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
