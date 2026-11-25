package com.grgbanking.wangdao.wudao.entity.vo.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @company 广州广电运通智能科技有限公司
 * @ClassName WDConfigDto
 * @Description
 * @Author xiaoma
 * @Date 2025/5/7 9:31
 * @Version 1.0
 */

@Data
@ApiModel("悟道配置信息编辑请求对象")
public class WDConfigEditReq {

    @ApiModelProperty(value = "配置ID", required = true)
    @NotBlank(message = "配置ID不能为空")
    private String id;

    @ApiModelProperty(value = "应用ID", required = true)
    @NotBlank(message = "应用ID不能为空")
    private String appid;

    @ApiModelProperty(value = "访问密钥", required = true)
    @NotBlank(message = "访问密钥不能为空")
    private String accessKey;

    @ApiModelProperty(value = "私密密钥", required = true)
    @NotBlank(message = "私密密钥不能为空")
    private String secretKey;

    @ApiModelProperty(value = "服务地址", required = true)
    @NotBlank(message = "服务地址不能为空")
    private String url;

    /**
     * 应用名称
     */
    @ApiModelProperty(value = "应用名称", required = true)
    @NotBlank(message = "应用名称不能为空")
    private String name;

    /**
     * 是否默认（0-否， 1-是）
     */
    @ApiModelProperty(value = "是否默认（0-否， 1-是）", required = true)
    @NotNull(message = "是否默认不能为空")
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
    @ApiModelProperty(value = "是否启用深度思考（0-否 1-是）", required = true)
    private Integer isDeepthink;

    /**
     * 是否启用联网搜索（0-否 1-是）
     */
    @ApiModelProperty(value = "是否启用联网搜索（0-否 1-是）", required = true)
    private Integer isOnlineSearch;

    /**
     * 是否启用文件上传（0-否 1-是）
     */
    @ApiModelProperty(value = "是否启用文件上传（0-否 1-是）", required = true)
    private Integer isUploadFile;

    /**
     * 是否启用联想搜索（0-否 1-是）
     */
    @ApiModelProperty(value = "是否启用联想搜索（0-否 1-是）", required = true)
    private Integer isAssociateSearch;



}
