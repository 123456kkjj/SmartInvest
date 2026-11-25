package com.grgbanking.wangdao.domain.param.write.material;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author lin
 * @date 2025-06-18
 */
@ApiModel(description = "数据中心 - 上传文件， 是否存在同名文件 Request VO")
@Data
public class FileExistRspVO {
    @ApiModelProperty("是否已存在同名文件，false-不存在同名文件，true-存在同名文件")
    private boolean isExist;

    @ApiModelProperty( "同名文件名")
    private List<String> existName;

}
