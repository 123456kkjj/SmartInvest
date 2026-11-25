package com.grgbanking.wangdao.domain.param.write.doc;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Set;

@Data
@ApiModel("写作 - 文档 - 删除请求")
public class WriteDocDeleteRequest {

    @ApiModelProperty("待删除文档ID")
    private Set<Long> ids;
}
