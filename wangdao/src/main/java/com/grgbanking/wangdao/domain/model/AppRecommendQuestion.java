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
* 聊天应用常见问题
* @TableName app_recommend_question
*/
@ApiModel("聊天应用常见问题")
@TableName("app_recommend_question")
@Data
@NoArgsConstructor
public class AppRecommendQuestion extends BaseEntity implements Serializable {

    public AppRecommendQuestion(Long configId, String question) {
        this.configId = configId;
        this.question = question;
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
    @ApiModelProperty("应用配置主键")
    private Long configId;

    /**
    * 角色主键
    */
    @ApiModelProperty("常见问题")
    private String question;

}
