package com.grgbanking.wangdao.service.system.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import com.amazonaws.auth.policy.Policy;
import com.amazonaws.auth.policy.Principal;
import com.amazonaws.auth.policy.Statement;
import com.amazonaws.auth.policy.actions.S3Actions;
import com.amazonaws.services.s3.model.*;
import com.grgbanking.wangdao.base.storage.LocalFileStorage;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.grgbanking.wangdao.base.config.MinioPropertiesConfig;
import com.grgbanking.wangdao.base.constant.Constants;
import com.grgbanking.wangdao.base.constant.OssType;
import com.grgbanking.wangdao.converter.SysFileInfoConverter;
import com.grgbanking.wangdao.domain.model.SysFileInfo;
import com.grgbanking.wangdao.domain.param.file.FileDataDTO;
import com.grgbanking.wangdao.domain.param.file.FileUploadResult;
import com.grgbanking.wangdao.domain.param.file.GetFileInfoDetailResponse;
import com.grgbanking.wangdao.domain.param.file.GetFileInfoListRequest;
import com.grgbanking.wangdao.mapper.SysFileInfoMapper;
import com.grgbanking.wangdao.service.system.ISysFileInfoService;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.joda.time.DateTime;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * 文件 Service 实现
 *
 * @author zhuokunteng
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysFileInfoServiceImpl extends ServiceImpl<SysFileInfoMapper, SysFileInfo> implements ISysFileInfoService {

    private final SysFileInfoConverter baseConverter;
    private final LocalFileStorage fileStorage;
    private final MinioPropertiesConfig minioPropertiesConfig;

    @Override
    public List<Bucket> getBuckets() {
        return fileStorage.listBuckets();
    }

    @Override
    public String getEndpoint() {
        return fileStorage.publicBase();
    }

    @PostConstruct
    public void init() {
        try {
            // 每次项目启动时检测ai-cloud-scene桶，无则创建
            this.createBucket(minioPropertiesConfig.getBucketName());
        } catch (Exception e) {
            log.error("[minio创建桶]桶初始化发生异常", e);
        }
    }

    @Override
    public void createBucket(@NonNull String bucketName) {
        if (fileStorage.doesBucketExistV2(bucketName)) {
            return;
        }

        CreateBucketRequest request = new CreateBucketRequest(bucketName);
        request.setCannedAcl(CannedAccessControlList.PublicRead);
        fileStorage.createBucket(request);

        // 自定义规则 -public桶禁止在直接访问桶位置时列出所有文件url
        String customPolicyText = this.getPublicPolicy(bucketName);
        fileStorage.setBucketPolicy(bucketName, customPolicyText);
        log.info("创建桶完毕，Bucket：{}", bucketName);
    }

    @Override
    public void removeBucket(@NonNull String bucketName) {
        fileStorage.deleteBucket(bucketName);
    }

    @Override
    public IPage<GetFileInfoDetailResponse> getFilePage(GetFileInfoListRequest request, boolean validateIdList) {
        Page<SysFileInfo> page = new Page<>(request.getPageNo(), request.getPageSize());
        if (validateIdList && CollectionUtil.isEmpty(request.getIdList())) {
            return new Page<GetFileInfoDetailResponse>(request.getPageNo(), request.getPageSize(), 0)
                    .setRecords(Lists.newArrayList());
        }
        // 查询结果
        IPage<SysFileInfo> entityPage = this.baseMapper.selectPage(page,
                Wrappers.<SysFileInfo>lambdaQuery()
                        .eq(SysFileInfo::getOssType, minioPropertiesConfig.getType())
                        .in(CollectionUtils.isNotEmpty(request.getIdList()), SysFileInfo::getId, request.getIdList())
                        .eq(StringUtils.isNotBlank(request.getFileName()), SysFileInfo::getBaseName, request.getFileName())
                        .orderByDesc(SysFileInfo::getId)
        );
        List<SysFileInfo> fileInfos = entityPage.getRecords();
        List<GetFileInfoDetailResponse> resultList = Lists.newArrayList();
        // 结果转换
        if (Objects.nonNull(fileInfos)) {
            fileInfos.forEach(fileInfo -> {
                String previewUrl = this.getPreviewUrl(fileInfo);
                String fileUrl = this.getFileUrl(fileInfo);
                GetFileInfoDetailResponse response = baseConverter.entityToGetDetailResponse(fileInfo);
                response.setPreviewUrl(previewUrl);
                response.setFileUrl(fileUrl);
                resultList.add(response);
            });
        }
        Page<GetFileInfoDetailResponse> result = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
        return result.setRecords(resultList);
    }

    /**
     * 获取预览地址
     * @param fileInfo
     * @return
     */
    @Override
    public String getPreviewUrl(SysFileInfo fileInfo){
        // fromCurrentContextPath 已含上下文路径 /api，这里只拼 /minio/...；按当前请求 Host 返回绝对地址，前端可直接打开
        String path = "/minio/".concat(fileInfo.getS3BucketName()).concat("/").concat(fileInfo.getS3Key());
        return ServletUriComponentsBuilder.fromCurrentContextPath()
                .path(path)
                .queryParam("inline", "true")
                .build()
                .toString();
    }

    public String getFileUrl(SysFileInfo fileInfo){
        return Constants.MINIO_URL_PREFIX.concat("/").concat(fileInfo.getS3BucketName()).concat("/").concat(fileInfo.getS3Key());
    }

    public String getFileFullUrl(SysFileInfo fileInfo){
        return getEndpoint().concat("/").concat(fileInfo.getS3BucketName()).concat("/").concat(fileInfo.getS3Key());
    }

    @Override
    public GetFileInfoDetailResponse getFileById(@NonNull Long id) {
        SysFileInfo fileInfo = getFileInfoByIdThrowExceptionIfNotFound(id);
        GetFileInfoDetailResponse response = baseConverter.entityToGetDetailResponse(fileInfo);
        response.setPreviewUrl(this.getPreviewUrl(fileInfo));
        response.setFileUrl(this.getFileUrl(fileInfo));
        return response;
    }

    @Override
    public ResponseEntity<InputStreamResource> getFileInputStreamById(@NonNull Long id) {
        SysFileInfo fileInfo = getFileInfoByIdThrowExceptionIfNotFound(id);
        S3Object s3Object = fileStorage.getObject(fileInfo.getS3BucketName(), fileInfo.getS3Key());
        return ResponseEntity.ok()
                .contentType(MediaType.valueOf(fileInfo.getContentType()))
                .body(new InputStreamResource(s3Object.getObjectContent()));
    }

    @Override
    public ResponseEntity<InputStreamResource> getFileInputStreamByBucketAndKey(@NonNull String bucketName, @NonNull String s3Key, boolean inline) {
        // 与其它服务同款：经带鉴权的 S3 客户端读取，不走匿名 HTTP，不依赖桶的匿名读策略
        S3Object s3Object = fileStorage.getObject(bucketName, s3Key);
        ObjectMetadata metadata = s3Object.getObjectMetadata();

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", metadata.getContentType() == null
                ? MediaType.APPLICATION_OCTET_STREAM_VALUE : metadata.getContentType());
        headers.add("Connection", "close");
        headers.add("Accept-Ranges", "bytes");
        String encodedKey = s3Key;
        try {
            encodedKey = URLEncoder.encode(s3Key, StandardCharsets.UTF_8.toString());
        } catch (UnsupportedEncodingException e) {
            log.error("设置文件名称异常", e);
        }
        headers.add("Content-Disposition", (inline ? "inline" : "attachment") + ";filename=" + encodedKey);
        headers.add("X-Frame-Options", "SAMEORIGIN");
        return ResponseEntity.ok()
                .headers(headers)
                .body(new InputStreamResource(s3Object.getObjectContent()));
    }

    @Override
    public ResponseEntity<byte[]> getFileByteArrayById(@NonNull Long id) {
        SysFileInfo fileInfo = getFileInfoByIdThrowExceptionIfNotFound(id);
        S3Object s3Object = fileStorage.getObject(fileInfo.getS3BucketName(), fileInfo.getS3Key());

        ResponseEntity<byte[]> entity = null;
        HttpHeaders headers = new HttpHeaders();

        //读取文件字节数组
        headers.add("Content-Type", fileInfo.getContentType());
        headers.add("Connection", "close");
        headers.add("Accept-Ranges", "bytes");
        try {
            headers.add("Content-Disposition",
                    "attachment;filename=" + new String(fileInfo.getOriginalName().getBytes("GB2312"), "ISO8859-1"));
        } catch (UnsupportedEncodingException e) {
            log.error("设置文件名称异常", e);
        }
        try {
            entity = new ResponseEntity<byte[]>(IOUtils.toByteArray(s3Object.getObjectContent()), headers, HttpStatus.OK);
        } catch (IOException e) {
            log.error("获取文件流异常", e);
        }
        return entity;
    }

    @Override
    public FileDataDTO getDataById(@NonNull Long id) {
        SysFileInfo fileInfo = getFileInfoByIdThrowExceptionIfNotFound(id);

        FileDataDTO data = new FileDataDTO();
        BeanUtil.copyProperties(fileInfo, data);

        data.setFileUrl(this.getFileUrl(fileInfo));
        data.setFullUrl(this.getFileFullUrl(fileInfo));

        return data;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public FileUploadResult uploadFile(@NonNull MultipartFile file) throws IOException {
        String uuid = UUID.randomUUID().toString().replaceAll("-", "").toLowerCase();
        String originalName = file.getOriginalFilename();
        String baseName = FilenameUtils.getBaseName(originalName);
        String extension = FilenameUtils.getExtension(originalName);
        long contentLength = file.getSize();
        String contentType = file.getContentType();
        String md5 = DigestUtils.md5Hex(file.getInputStream()).toLowerCase();
        // 由于存在中文开头的文件名，因此改用md5拼接s3Key 2023.08.18 ljh
        String key = md5 + "-" + uuid + "." + extension;

        String endpoint = minioPropertiesConfig.getEndpoint();
        String bucketName = minioPropertiesConfig.getBucketName();
        String type = minioPropertiesConfig.getType();

        SysFileInfo fileInfo = new SysFileInfo();
        fileInfo.setOssType(OssType.valueOf(type))
                .setOriginalName(originalName).setBaseName(baseName).setExtension(extension)
                .setContentLength(contentLength).setContentType(contentType).setMd5(md5)
                .setS3BucketName(bucketName).setS3Key(key);
        this.baseMapper.insert(fileInfo);
        FileUploadResult fileResult = new FileUploadResult(fileInfo.getId(), fileInfo.getS3BucketName(), fileInfo.getS3Key(), endpoint);

        ObjectMetadata objectMetadata = new ObjectMetadata();
        objectMetadata.setContentLength(contentLength);
        objectMetadata.setContentType(contentType);
        fileStorage.putObject(bucketName, key, file.getInputStream(), objectMetadata);

        return fileResult;
    }

    @Override
    public void deleteFileById(@NonNull Long id) {
        SysFileInfo fileInfo = getFileInfoByIdThrowExceptionIfNotFound(id);
        this.baseMapper.deleteById(id);
        if (fileStorage.doesObjectExist(fileInfo.getS3BucketName(), fileInfo.getS3Key())) {
            fileStorage.deleteObject(fileInfo.getS3BucketName(), fileInfo.getS3Key());
        }
    }

    private SysFileInfo getFileInfoByIdThrowExceptionIfNotFound(@NonNull Long id) {
        SysFileInfo fileInfo = this.baseMapper.selectOne(Wrappers.<SysFileInfo>lambdaQuery()
                .eq(SysFileInfo::getId, id).eq(SysFileInfo::getOssType, minioPropertiesConfig.getType()));
        Assert.notNull(fileInfo, "找不到文件");
        return fileInfo;
    }

    /**
     * 获取桶的accessPolicy配置
     * 默认为可以不经过登录直接访问文件，但禁止在直接访问桶位置时列出所有文件url
     * @param bucketName
     * @return
     */
    private String getPublicPolicy(String bucketName) {
        Statement allowAllS3Stmt = new Statement(Statement.Effect.Allow)
                .withPrincipals(Principal.AllUsers)
                .withActions(
                        S3Actions.GetBucketLocation,
                        S3Actions.ListBucketMultipartUploads)
                .withResources(new com.amazonaws.auth.policy.Resource("arn:aws:s3:::" + bucketName));
        Statement allowCustomS3Stmt = new Statement(Statement.Effect.Allow)
                .withPrincipals(Principal.AllUsers)
                .withActions(
                        S3Actions.AbortMultipartUpload,
                        S3Actions.DeleteObject,
                        S3Actions.GetObject,
                        S3Actions.ListMultipartUploadParts,
                        S3Actions.PutObject
                )
                .withResources(new com.amazonaws.auth.policy.Resource("arn:aws:s3:::" + bucketName + "/*"));
        Policy allS3ActionsPolicy = new Policy()
                .withId("AllS3ActionsPolicy")
                .withStatements(allowAllS3Stmt, allowCustomS3Stmt);
        String policyJson = allS3ActionsPolicy.toJson();
        log.info("policy json:{}", policyJson);
        return policyJson;
    }

}
