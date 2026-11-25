package com.grgbanking.wangdao.domain.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
* 常见问题
* @TableName chat_faq
*/
@ApiModel("聊天助手常见问题")
@TableName("chat_faq")
@Data
@NoArgsConstructor
public class ChatFAQ extends BaseEntity implements Serializable {

    public ChatFAQ(Long modelId, String faq, String libraries) {
        this.modelId = modelId;
        this.faq = faq;
        this.libraries = libraries;
    }

    /**
    * id
    */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty("id")
    private Long id;
    /**
    * 助手主键
    */
    @ApiModelProperty("助手主键")
    private Long modelId;
    /**
     * 领域字典项
     */
    @TableField("domain_dic")
    @ApiModelProperty("领域字典项")
    private String department;
    /**
    * 角色主键
    */
    @ApiModelProperty("常见问题")
    private String faq;

    /**
     * 知识库
     */
    @ApiModelProperty("知识库")
    private String libraries;

    /**
    * 备注
    */
    @ApiModelProperty("备注")
    private String remark;

}
