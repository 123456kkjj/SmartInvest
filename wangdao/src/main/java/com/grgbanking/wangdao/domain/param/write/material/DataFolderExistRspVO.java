package com.grgbanking.wangdao.domain.param.write.material;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author lin
 * @date 2025-06-18
 */
@ApiModel(description = "数据中心 - 上传文件夹， 是否存在同名文件夹 Request VO")
@Data
public class DataFolderExistRspVO {

    @ApiModelProperty( "是否已存在同名文件夹，false-不存在同名文件夹，true-存在同名文件夹")
    private boolean isExist;


}
