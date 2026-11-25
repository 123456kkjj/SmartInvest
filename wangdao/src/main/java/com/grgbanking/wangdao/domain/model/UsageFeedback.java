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
* 使用反馈表
* @TableName usage_feedback
*/
@ApiModel("使用反馈")
@TableName("usage_feedback")
@Data
@NoArgsConstructor
public class UsageFeedback extends BaseEntity implements Serializable {

    /**
    * id
    */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty("id")
    private Long id;
    /**
    * 反馈类型 1-故障 2-建议 3-投诉
    */
    @ApiModelProperty("反馈类型 1-故障 2-建议 3-投诉")
    private Integer dataType;
    /**
    * 反馈内容
    */
    @ApiModelProperty("反馈内容")
    private String dataContent;
    /**
     * 反馈来源 1-pc 2-微信
     */
    @ApiModelProperty("反馈来源 1-pc 2-微信")
    private Integer dataSource;
    /**
     * 联系方式
     */
    @ApiModelProperty("联系方式")
    private String contactWay;
    /**
     * 处理结果 0-未处理 1-已处理
     */
    @ApiModelProperty("处理结果 0-未处理 1-已处理")
    private Integer handleResult;
    /**
    * 备注
    */
    @ApiModelProperty("备注")
    private String remark;

}
