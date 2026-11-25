package com.grgbanking.wangdao.domain.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.grgbanking.wangdao.base.annotation.EnumValue;
import com.grgbanking.wangdao.base.constant.AssistantTypeConstants;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
* 聊天助手信息表
* @TableName chat_model
*/
@Data
@Accessors(chain = true)
@TableName("chat_model")
@ApiModel("聊天助手")
public class ChatAssistant extends BaseEntity implements Serializable {

    /**
    * id
    */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty("id")
    private Long id;
    /**
     * 助手类型 1-AI助手 2-通用助手 3-银行智能客服 4-国资AI助手
     */
    @ApiModelProperty("助手类型 1-AI助手 2-通用助手 3-银行智能客服 4-国资AI助手")
    private Integer modelType;

    @NotNull(message = "[助手分级]不能为空")
    @ApiModelProperty(value = "助手分级 1-独立 2-集合 3-子集")
    @EnumValue(enumClass = AssistantTypeConstants.class, keyColumn = "value")
    private Integer assistantType;

    @ApiModelProperty(value = "父助手ID")
    private Integer parentId;
    /**
    * 助手名称
    */
    @ApiModelProperty("助手名称")
    private String modelName;
    /**
     * 助手编码
     */
    @ApiModelProperty("助手编码")
    private String modelCode;
    /**
    * 助手描述
    */
    @ApiModelProperty("助手描述")
    private String modelDesc;
    /**
     * 欢迎语
     */
    @ApiModelProperty("欢迎语")
    private String welcome;
    /**
     * 助手请求地址
     */
    @ApiModelProperty("默认项 （只存在一个）")
    private Boolean defaultKey;
    /**
     * 是否展示
     */
    @ApiModelProperty("电脑端是否展示")
    private Boolean showKey;
    /**
     * 是否展示
     */
    @ApiModelProperty("微信端是否展示")
    private Boolean showWechat;
    /**
     * 排序
     */
    @ApiModelProperty("排序")
    private Integer orderNum;
    /**
     * 访问方式 1-提问 2-跳转
     */
    @ApiModelProperty("访问方式 1-提问 2-跳转")
    private Integer useType;

    /**
     * 评价形式 0无评价,1点赞点踩评价,2星级评价 默认0
     */
    @ApiModelProperty("评价形式 0无评价,1点赞点踩评价,2星级评价 默认0")
    private Integer evaluateType;

    /**
     * 助手跳转地址
     */
    @ApiModelProperty("助手跳转地址")
    private String modelUrl;

    /**
     * 通用模型请求地址
     */
    @ApiModelProperty("通用模型请求地址")
    private String normalModelUrl;
    /**
     * 问题请求地址
     */
    @ApiModelProperty("问题请求地址")
    private String questionUrl;
    /**
     * 问题请求地址-gi求数据
     */
    @ApiModelProperty("问题请求地址-gi求数")
    private String questionDataUrl;

    /**
     * 关键词请求地址
     */
    @ApiModelProperty("关键词请求地址")
    private String keywordUrl;

    /**
     * 关键词查找领域
     */
    @ApiModelProperty("关键词查找领域")
    private String keywordDomain;

    /**
     * web端图标
     */
    @ApiModelProperty("web端图标")
    private String webIcon;

    /**
     * 微信端图标
     */
    @ApiModelProperty("微信端图标")
    private String wechatIcon;

    /**
     * 推流方式
     */
    @ApiModelProperty("推流方式 0-不推流，1-增量 2-全量")
    private Integer streamType;

    /**
     * 默认知识库
     */
    @ApiModelProperty("默认知识库")
    private String defaultLibrary;

    @ApiModelProperty("联想标识 0-关闭 1-开启")
    private int thinkFlag;

    @ApiModelProperty("联想开始符")
    private String thinkHead;

    @ApiModelProperty("联想结束符")
    private String thinkTail;

    @ApiModelProperty("是否有开屏按钮，默认false")
    private boolean startButton;

    /**
     * 是否支持深度思考
     */
    @ApiModelProperty("是否支持深度思考")
    private boolean deepThinkFlag;

    /**
     * 深度思考地址
     */
    @ApiModelProperty("深度思考地址")
    private String deepThinkUrl;

    /**
     * 是否支持联网搜索
     */
    @ApiModelProperty("是否支持联网搜索")
    private boolean webSearchFlag;

    /**
     * 是否支持文件解析
     */
    @ApiModelProperty("是否支持文件解析")
    private boolean fileTransferFlag;

    /**
     * 是否进行文本风险检测
     */
    @ApiModelProperty("是否进行文本风险检测")
    private boolean textCheckFlag;

    /**
    * 备注
    */
    @ApiModelProperty("备注")
    private String remark;

    /**
     * 常见问题列表
     */
    @TableField(exist = false)
    @ApiModelProperty("常见问题列表")
    private List<String> faqList;

    /**
     * 常见问题集合
     */
    @TableField(exist = false)
    @ApiModelProperty("常见问题集合")
    private Map<String, String> faqMap;
}
