package com.grgbanking.wangdao.domain.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@ApiModel("问答写作")
@TableName("chat_write")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class ChatWrite extends BaseEntity implements Serializable {

    /**
    * id
    */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty("id")
    private Long id;
    /**
    * 流水号
    */
    @ApiModelProperty("流水号")
    private String chatNo;
    /**
     * 写作内容
     */
    @ApiModelProperty(value = "写作内容")
    private String writeArticle;
    /**
    * 选定文本
    */
    @ApiModelProperty("选定文本")
    private String writeText;
    /**
     * 章节ID
     */
    @ApiModelProperty("章节ID")
    private String writeId;
    /**
     * 写作类型
     */
    @ApiModelProperty("写作类型")
    private String writeType;
    /**
     * 附加信息
     */
    @ApiModelProperty("附加信息")
    private String writeExtras;
    /**
     * 响应内容
     */
    @ApiModelProperty("响应内容")
    private String writeResponse;
    /**
     * 写入标识 0-否 1-是
     */
    @ApiModelProperty("写入标识")
    private Boolean writeFlag;
    /**
    * 备注
    */
    @ApiModelProperty("备注")
    private String remark;

}
