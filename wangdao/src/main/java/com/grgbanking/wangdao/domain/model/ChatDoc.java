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

@ApiModel("问答文档")
@TableName("chat_doc")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class ChatDoc extends BaseEntity implements Serializable {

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
    * 流水号
    */
    @ApiModelProperty("流水号")
    private String chatNo;
    /**
     * 标题
     */
    @ApiModelProperty("标题")
    private String title;
    /**
     * 摘要
     */
    @ApiModelProperty("摘要")
    private String summary;
    /**
     * 大纲
     */
    @ApiModelProperty("大纲")
    private String outline;
    /**
     * 全文内容
     */
    @ApiModelProperty("全文内容")
    private String content;
    /**
    * 备注
    */
    @ApiModelProperty("备注")
    private String remark;

}
