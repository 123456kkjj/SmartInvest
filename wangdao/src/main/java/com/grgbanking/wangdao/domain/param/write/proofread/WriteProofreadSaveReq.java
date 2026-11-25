package com.grgbanking.wangdao.domain.param.write.proofread;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Set;


@Data
@ApiModel("写作 - 文章校对配置 - 保存请求")
public class WriteProofreadSaveReq {

    @ApiModelProperty("校对项名称")
    private String name;

    @ApiModelProperty("校对项类型 0-常规 1-敏感")
    private Integer type;

    @ApiModelProperty("关键词")
    private Set<String> keyword_list;

}
