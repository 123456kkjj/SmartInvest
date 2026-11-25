package com.grgbanking.wangdao.wudao.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 悟道配置信息
 * @TableName wd_config_info
 */
@TableName(value ="wd_config_info")
@Data
public class WdConfigInfoPO implements Serializable {
    /**
     * 
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 应用名称
     */
    @TableField(value = "name")
    private String name;

    /**
     * 访问密钥
     */
    @TableField(value = "access_key")
    private String accessKey;

    /**
     * 私密密钥
     */
    @TableField(value = "secret_key")
    private String secretKey;

    /**
     * APPID
     */
    @TableField(value = "appid")
    private String appid;

    /**
     * 请求地址
     */
    @TableField(value = "url")
    private String url;

    /**
     * 是否默认（0-否， 1-是）
     */
    @TableField(value = "is_default")
    private Integer isDefault;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 图标地址
     */
    @TableField(value = "icon_url")
    private String iconUrl;

    /**
     * 应用描述
     */
    @TableField(value = "app_desc")
    private String appDesc;

    /**
     * 欢迎语
     */
    @TableField(value = "welcome_msg")
    private String welcomeMsg;

    /**
     * 是否启用深度思考（0-否 1-是）
     */
    @TableField(value = "is_deepthink")
    private Integer isDeepthink;

    /**
     * 是否启用联网搜索（0-否 1-是）
     */
    @TableField(value = "is_online_search")
    private Integer isOnlineSearch;

    /**
     * 是否启用文件上传（0-否 1-是）
     */
    @TableField(value = "is_upload_file")
    private Integer isUploadFile;

    /**
     * 是否启用联想搜索（0-否 1-是）
     */
    @TableField(value = "is_associate_search")
    private Integer isAssociateSearch;

    /**
     * 推荐问配置方式（0-无配置 1-调用悟道 2-本地配置 3-调用服务）
     */
    @TableField(value = "recommend_question_type")
    private Integer recommendQuestionType;

    /**
     * 调用服务地址（推荐问配置为调用服务是有）
     */
    @TableField(value = "service_url")
    private String serviceUrl;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}