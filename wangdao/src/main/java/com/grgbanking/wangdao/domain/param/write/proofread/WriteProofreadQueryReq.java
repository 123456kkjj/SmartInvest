package com.grgbanking.wangdao.domain.param.write.proofread;

import com.grgbanking.wangdao.base.entity.PageQueryModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
@ApiModel("写作 - 文章校对配置 - 查询请求")
public class WriteProofreadQueryReq extends PageQueryModel {

    @ApiModelProperty("校对项名称")
    private String name;

    @ApiModelProperty("校对项类型 1-常规 2-敏感")
    private Integer type;
    
}
