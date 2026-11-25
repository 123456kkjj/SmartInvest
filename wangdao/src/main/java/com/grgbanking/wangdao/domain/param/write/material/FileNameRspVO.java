package com.grgbanking.wangdao.domain.param.write.material;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author lin
 * @date 2025-06-17
 */
@ApiModel(description = "数据中心 - 上传文件， 是否存在同名文件 Request VO")
@Data
public class FileNameRspVO {

    @ApiModelProperty( "父文件夹id")
    private Long parentId;

    @ApiModelProperty( "传入文件名字")
   private List<String> fileName;
}
