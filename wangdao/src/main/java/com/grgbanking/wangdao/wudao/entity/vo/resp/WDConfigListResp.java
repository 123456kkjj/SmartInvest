package com.grgbanking.wangdao.wudao.entity.vo.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @company 广州广电运通智能科技有限公司
 * @ClassName WDConfigDto
 * @Description
 * @Author xiaoma
 * @Date 2025/5/7 9:31
 * @Version 1.0
 */

@Data
@ApiModel("悟道配置信息查询响应对象")
public class WDConfigListResp {

    @ApiModelProperty(value = "配置ID")
    private String id;

    @ApiModelProperty(value = "应用ID")
    private String appid;

    @ApiModelProperty(value = "访问密钥")
    private String accessKey;

    @ApiModelProperty(value = "私密密钥")
    private String secretKey;

    @ApiModelProperty(value = "服务地址")
    private String url;

    /**
     * 应用名称
     */
    @ApiModelProperty(value = "应用名称")
    private String name;

    /**
     * 是否默认（0-否， 1-是）
     */
    @ApiModelProperty(value = "是否默认（0-否， 1-是）")
    private Integer isDefault;


    /**
     * 图标地址
     */
    @ApiModelProperty(value = "图标地址")
    private String iconUrl;

    /**
     * 应用描述
     */
    @ApiModelProperty(value = "应用描述")
    private String appDesc;

    /**
     * 欢迎语
     */
    @ApiModelProperty(value = "欢迎语")
    private String welcomeMsg;

    /**
     * 是否启用深度思考（0-否 1-是）
     */
    @ApiModelProperty(value = "是否启用深度思考（0-否 1-是）")
    @NotNull(message = "是否启用深度思考不能为空")
    private Integer isDeepthink;

    /**
     * 是否启用联网搜索（0-否 1-是）
     */
    @ApiModelProperty(value = "是否启用联网搜索（0-否 1-是）")
    @NotNull(message = "是否启用联网搜索不能为空")
    private Integer isOnlineSearch;

    /**
     * 是否启用文件上传（0-否 1-是）
     */
    @ApiModelProperty(value = "是否启用文件上传（0-否 1-是）")
    @NotNull(message = "是否启用文件上传不能为空")
    private Integer isUploadFile;

    /**
     * 是否启用联想搜索（0-否 1-是）
     */
    @ApiModelProperty(value = "是否启用联想搜索（0-否 1-是）")
    @NotNull(message = "是否启用联想搜索不能为空")
    private Integer isAssociateSearch;


    /**
     * 推荐问配置方式（0-无配置 1-调用悟道 2-本地配置 3-调用服务）
     */
    @ApiModelProperty(value = "推荐问配置方式（0-无配置 1-调用悟道 2-本地配置 3-调用服务）")
    private Integer recommendQuestionType;

    /**
     * 调用服务地址（推荐问配置为调用服务是有）
     */
    @ApiModelProperty(value = "调用服务地址（推荐问配置为调用服务时有）")
    private String serviceUrl;


    @ApiModelProperty("本地配置的推荐问（推荐问配置为本地配置时有）")
    private List<String> localRecommendQuestions;

}
