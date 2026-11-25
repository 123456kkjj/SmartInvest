package com.grgbanking.wangdao.domain.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDate;

/**
* 问答知识库
* @TableName chat_library
*/
@ApiModel("问答知识库")
@TableName("chat_library")
@Data
@Accessors(chain = true)
@NoArgsConstructor
public class ChatLibrary extends BaseEntity implements Serializable {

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
    * 数据来源
    */
    @ApiModelProperty("数据来源")
    private String dataFrom;
    /**
     * 数据类别
     */
    @ApiModelProperty("数据类别")
    private String dataCategory;
    /**
     * 文件名
     */
    @ApiModelProperty("文件名")
    private String fileName;
    /**
     * 文件地址
     */
    @ApiModelProperty("文件地址")
    private String fileUrl;
    /**
     * 发布单位
     */
    @ApiModelProperty("发布单位")
    private String publishOrg;
    /**
     * 发布单位
     */
    @ApiModelProperty("发布日期")
    private LocalDate publishDate;
    /**
    * 备注
    */
    @ApiModelProperty("备注")
    private String remark;

}
