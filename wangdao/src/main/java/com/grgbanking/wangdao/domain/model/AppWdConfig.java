package com.grgbanking.wangdao.domain.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 聊天应用悟道配置
 * @TableName app_wd_config
 */
@Data
@Accessors(chain = true)
@TableName("app_wd_config")
@ApiModel("聊天应用悟道配置")
public class AppWdConfig extends BaseEntity implements Serializable {

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty("id")
    private Long id;

    /**
     * 应用名称
     */
    @ApiModelProperty("应用名称")
    private String appName;

    /**
     * 应用描述
     */
    @ApiModelProperty("应用描述")
    private String appDesc;

    /**
     * 欢迎语
     */
    @ApiModelProperty("欢迎语")
    private String welcome;

    @ApiModelProperty("appid")
    private String appid;

    @ApiModelProperty("accessKey")
    private String accessKey;

    @ApiModelProperty("secretKey")
    private String secretKey;

    @ApiModelProperty("服务地址")
    private String serverUrl;

    /**
     * 是否默认模型
     */
    @ApiModelProperty("是否默认模型")
    private boolean defaultKey;

    /**
     * 是否展示 （false-否 true-是）
     */
    @ApiModelProperty("是否展示 （false-否 true-是）")
    private boolean showKey;


    /**
     * 网页图标
     */
    @ApiModelProperty("网页图标")
    private String showIcon;

    /**
     * 排序号
     */
    @ApiModelProperty("排序号")
    private Integer orderNum;

    /**
     * 是否支持深度思考
     */
    @ApiModelProperty("是否支持深度思考")
    private boolean deepThinkFlag;

    /**
     * 是否支持文件解析
     */
    @ApiModelProperty("是否支持文件上传")
    private boolean uploadFileFlag;

    /**
     * 是否支持联网搜索
     */
    @ApiModelProperty("是否支持联网搜索（false-否 true-是）")
    private boolean webSearchFlag;

    /**
     * 联网搜索地址
     */
    @ApiModelProperty("联网搜索地址")
    private String webSearchUrl;

    /**
     * 是否支持问题联想（false-否 true-是）
     */
    @ApiModelProperty("是否支持问题联想（false-否 true-是）")
    private boolean questionAssociateFlag;

    /**
     * 问题联系服务地址
     */
    @ApiModelProperty("问题联系服务地址")
    private String questionAssociateUrl;

    /**
     * 是否启用推荐问题
     */
    @ApiModelProperty("是否启用推荐问题（false-否 true-是）")
    private boolean recommendQuestionFlag;

    /**
     * 推荐问配置方式（1-调用悟道 2-本地配置 3-调用服务）
     */
    @ApiModelProperty("推荐问配置方式（1-调用悟道 2-本地配置 3-调用服务）")
    private Integer recommendQuestionType;

    /**
     * 推荐问题服务地址
     */
    @ApiModelProperty("推荐问题服务地址（配置方式为3时使用）")
    private String recommendQuestionUrl;

}
