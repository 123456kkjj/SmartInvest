package com.grgbanking.wangdao.domain.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.grgbanking.wangdao.base.constant.OssType;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 文件信息
 *
 * @author zhuokunteng
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@TableName("sys_file_info")
@EqualsAndHashCode(callSuper = true)
public class SysFileInfo extends BaseEntity implements Serializable {

    /**
     * 自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 对象存储类型
     */
    private OssType ossType;

    /**
     * 文件原始名称
     */
    private String originalName;

    /**
     * 文件名称（去除分隔符和扩展名）
     */
    private String baseName;

    /**
     * 拓展名
     */
    private String extension;

    /**
     * 内容长度
     */
    private Long contentLength;

    /**
     * 内容类型
     */
    private String contentType;

    /**
     * S3 桶名称
     */
    private String s3BucketName;

    /**
     * S3 文件 Key
     */
    private String s3Key;

    /**
     * 文件 MD5
     */
    private String md5;

    /**
     * 文件上传标识
     */
    private String uploadId;

    /**
     * 分片数量
     */
    private Integer partCount;

    /**
     * 文件状态
     */
    private Integer fileStatus;
}
