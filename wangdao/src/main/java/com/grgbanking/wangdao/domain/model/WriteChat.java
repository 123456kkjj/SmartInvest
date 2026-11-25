package com.grgbanking.wangdao.domain.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.google.common.collect.Lists;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@ApiModel("写作聊天记录")
@TableName("write_chat")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class WriteChat extends BaseEntity implements Serializable {

    /**
    * id
    */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty("id")
    private Long id;
    /**
     * 文档ID
     */
    @ApiModelProperty("文档ID")
    private Long docId;
    /**
     * 流水号
     */
    @ApiModelProperty(value = "流水号")
    private String chatNo;
    /**
     * 聊天类型： 1-AI助手
     */
    @ApiModelProperty("聊天类型： 1-AI助手")
    private Integer type;
    /**
    * 用户提问内容
    */
    @ApiModelProperty("用户提问内容")
    private String question;
    /**
     * AI回答内容
     */
    @ApiModelProperty("AI回答内容")
    private String answer;
    /**
     * 引用文件内容
     */
    @ApiModelProperty("引用文件内容")
    private String reference;

    @ApiModelProperty("文件id，用逗号分割")
    private String fileId;
}
