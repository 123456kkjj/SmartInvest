package com.grgbanking.wangdao.domain.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
* 助手权限表
* @TableName model_auth
*/
@ApiModel("聊天助手-用户权限")
@TableName("chat_auth")
@Data
@NoArgsConstructor
public class ChatAuth extends BaseEntity implements Serializable {

    public ChatAuth(Long modelId, Long userId) {
        this.modelId = modelId;
        this.userId = userId;
    }

    /**
    * id
    */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty("id")
    private Long id;
    /**
    * 模型主键
    */
    @ApiModelProperty("助手主键")
    private Long modelId;
    /**
    * 用户主键
    */
    @ApiModelProperty("用户主键")
    private Long userId;
    /**
    * 备注
    */
    @ApiModelProperty("备注")
    private String remark;

}
