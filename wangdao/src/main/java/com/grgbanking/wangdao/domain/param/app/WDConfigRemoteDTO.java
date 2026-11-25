package com.grgbanking.wangdao.domain.param.app;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.HexUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.digest.HMac;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import javax.validation.constraints.NotBlank;
import java.util.Date;

@Data
@ApiModel("悟道配置信息DTO")
public class WDConfigRemoteDTO {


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
    private String serverUrl;

    /**
     * 获取发送消息的url
     * @return
     */
    public String chatMessagesUrl() {

        return this.getServerUrl() + StrUtil.SLASH + "apps" + StrUtil.SLASH + this.getAppid() + StrUtil.SLASH + "chat-messages";
    }


    /**
     * 获取创建对话的url
     * @return
     */
    public String createConversationsUrl() {

        return this.getServerUrl() + StrUtil.SLASH + "apps" + StrUtil.SLASH + this.getAppid() + StrUtil.SLASH + "conversations";
    }


    /**
     * 获取对话列表的url
     * @param userId
     * @param limit
     * @return
     */
    public String conversationsListUrl(String userId, int limit) {
        return this.getServerUrl() + StrUtil.SLASH + "apps" + StrUtil.SLASH + this.getAppid() + StrUtil.SLASH + "conversations?user_id=" + userId + "&limit=" + limit;
    }


    /**
     * 获取对话详情的url
     * @param conversationId
     * @param userId
     * @param limit
     * @return
     */
    public String conversationDetailUrl(String conversationId, String userId, int limit) {

        return this.getServerUrl() + StrUtil.SLASH + "apps" + StrUtil.SLASH + this.getAppid() + StrUtil.SLASH + "conversations" +  StrUtil.SLASH  + conversationId + "?user_id=" + userId + "&limit=" + limit;
    }

    /**
     * 获取推荐问题的url
     * @param messageId
     * @return
     */
    public String suggestedQuestionUrl(String messageId, String userId) {

        return this.getServerUrl() + StrUtil.SLASH + "apps" + StrUtil.SLASH + this.getAppid() + StrUtil.SLASH + "messages" + StrUtil.SLASH + messageId + StrUtil.SLASH + "suggested?user_id=" + userId;
    }


    /**
     * 获取删除会话的url
     * @param conversationId
     * @return
     */
    public String deleteConversationUrl(String conversationId) {
        return this.getServerUrl() + StrUtil.SLASH + "apps" + StrUtil.SLASH + this.getAppid() + StrUtil.SLASH + "conversations" +  StrUtil.SLASH  + conversationId;
    }


    /**
     * 停止会话的url
     * @param taskId
     * @return
     */
    public String stopConversationUrl(String taskId) {
        return this.getServerUrl() + StrUtil.SLASH + "apps" + StrUtil.SLASH + this.getAppid() + StrUtil.SLASH + "chat-messages" + StrUtil.SLASH + taskId +  StrUtil.SLASH + "stop";
    }


    /**
     * 上传的url
     * @return
     */
    public String fileUploadUrl() {
        return this.getServerUrl() + StrUtil.SLASH + "file" + StrUtil.SLASH + "upload";
    }

    public MultiValueMap<String, String> reqHeaders() {
        MultiValueMap<String, String> headerMap = new LinkedMultiValueMap<>();
        String dateTime = DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN);
        String requestId = IdUtil.fastUUID();
        String signData = requestId +":" + dateTime;
        HMac hMac = SecureUtil.hmacSha1(this.getSecretKey());
        byte[] digest = hMac.digest(signData);
        String sign = HexUtil.encodeHexStr(digest);
        headerMap.add("Request-Id", requestId);
        headerMap.add("Request-Time", dateTime);
        headerMap.add("Access-Key", this.getAccessKey());
        headerMap.add("Access-Sign", sign);
        return headerMap;
    }
}
