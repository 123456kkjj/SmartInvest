package com.grgbanking.wangdao.domain.param.write.material;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author lin
 * @date 2025-06-18
 */
@Data
@ApiModel(description = "新建文件VO")
public class CreateFolderReqVO {

    @ApiModelProperty( "父文件夹id 根节点为-1")
    private Long parentId;
    @ApiModelProperty( "文件夹名称")
    private String folderName;
}
