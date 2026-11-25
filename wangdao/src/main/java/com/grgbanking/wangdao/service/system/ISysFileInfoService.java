package com.grgbanking.wangdao.service.system;

import com.amazonaws.services.s3.model.Bucket;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.SysFileInfo;
import com.grgbanking.wangdao.domain.param.file.*;
import lombok.NonNull;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * 文件 Service
 *
 * @author zhuokunteng
 */
public interface ISysFileInfoService extends IService<SysFileInfo> {

    /**
     * 查询所有桶
     *
     * @return 所有桶
     */
    List<Bucket> getBuckets();

    /**
     * 获取s3地址
     *
     * @return
     */
    String getEndpoint();

    /**
     * 创建桶
     *
     * @param bucketName 桶名称
     */
    void createBucket(@NonNull String bucketName);

    /**
     * 删除桶
     *
     * @param bucketName 桶名称
     */
    void removeBucket(@NonNull String bucketName);

    /**
     * 获取预览地址
     *
     * @param fileInfo
     * @return
     */
    String getPreviewUrl(SysFileInfo fileInfo);

    /**
     * 查询文件详情
     *
     * @param id 文件主键
     * @return 文件详情
     */
    GetFileInfoDetailResponse getFileById(@NonNull Long id);

    /**
     * 分页查询多个文件信息列表
     *
     * @param request 分页查询参数
     * @return 文件详情信息列表
     */
    IPage<GetFileInfoDetailResponse> getFilePage(GetFileInfoListRequest request, boolean validateIdList);

    /**
     * 获取文件 InputStream
     *
     * @param id 文件主键
     */
    ResponseEntity<InputStreamResource> getFileInputStreamById(@NonNull Long id);

    /**
     * 按桶和对象 key 获取文件 InputStream（预览代理用）
     *
     * @param bucketName 桶名称
     * @param s3Key      对象 key
     * @param inline     true 浏览器内联预览，false 下载
     */
    ResponseEntity<InputStreamResource> getFileInputStreamByBucketAndKey(@NonNull String bucketName, @NonNull String s3Key, boolean inline);

    /**
     * 获取文件 byte[]
     *
     * @param id 文件主键
     */
    ResponseEntity<byte[]> getFileByteArrayById(@NonNull Long id);

    /**
     * 上传文件
     *
     * @param file 文件
     * @return 文件主键
     */
    FileUploadResult uploadFile(@NonNull MultipartFile file) throws IOException;

    /**
     * 删除文件
     *
     * @param id 文件主键
     */
    void deleteFileById(@NonNull Long id);

    FileDataDTO getDataById(@NonNull Long id);

}
