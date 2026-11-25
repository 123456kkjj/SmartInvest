package com.grgbanking.wangdao.domain.param.write.common;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author huangliwen
 * @date 2025/8/5 16:16
 * @description:
 */

@Data
@ApiModel(value = "删除请求参数")
public class WriteDeleteRequest {

    @ApiModelProperty(value = "ID数组", required = true)
    @NotNull(message = "ID不能为空")
    private List<Long> ids;
}
