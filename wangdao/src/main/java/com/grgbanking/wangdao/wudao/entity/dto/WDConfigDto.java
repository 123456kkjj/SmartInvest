package com.grgbanking.wangdao.wudao.entity.dto;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.annotation.TableField;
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
@ApiModel("悟道配置信息DTO")
public class WDConfigDto {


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
    @ApiModelProperty(value = "调用服务地址（推荐问配置为调用服务是有）")
    private String serviceUrl;


    /**
     * 获取发送消息的url
     * @return
     */
    public String sendMessagesUrl() {

        return this.getUrl() + StrUtil.SLASH + this.getAppid() + StrUtil.SLASH + "chat-messages";
    }


    /**
     * 获取创建对话的url
     * @return
     */
    public String createConversationsUrl() {

        return this.getUrl() + StrUtil.SLASH + this.getAppid() + StrUtil.SLASH + "conversations";
    }


    /**
     * 获取对话列表的url
     * @param userId
     * @param limit
     * @return
     */
    public String conversationsListUrl(String userId, int limit) {

        return this.getUrl() + StrUtil.SLASH + this.getAppid() + StrUtil.SLASH + "conversations?user_id=" + userId + "&limit=" + limit;
    }


    /**
     * 获取对话详情的url
     * @param conversationId
     * @param userId
     * @param limit
     * @return
     */
    public String conversationDetailUrl(String conversationId, String userId, int limit) {

        return this.getUrl() + StrUtil.SLASH + this.getAppid() + StrUtil.SLASH + "conversations/" + conversationId + "?user_id" + userId + "&limit=" + limit;
    }


    /**
     * 获取删除会话的url
     * @param conversationId
     * @return
     */
    public String deleteConversationUrl(String conversationId) {
        return this.getUrl() + StrUtil.SLASH + this.getAppid() + StrUtil.SLASH + "conversations/" + conversationId;
    }


    /**
     * 停止会话的url
     * @param taskId
     * @return
     */
    public String stopConversationUrl(String taskId) {
        return this.getUrl() + StrUtil.SLASH + this.getAppid() + StrUtil.SLASH + "chat-messages/" + taskId + "/stop";
    }

    /**
     * 推荐问的url
     * @return
     */
    public String suggestQuestionUrl(String messageId, String userId) {
        return this.getUrl() + StrUtil.SLASH + this.getAppid() + StrUtil.SLASH + "messages/" + messageId + "/suggested?user_id=" + userId;
    }

    /**
     * 文件上传的url
     * @return
     */
    public String fileUploadUrl() {
        return StrUtil.subBefore(this.getUrl(), StrUtil.SLASH, true) + "/file/upload";
    }


}
