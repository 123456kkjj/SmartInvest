package com.grgbanking.wangdao.domain.param.write.ai;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@ApiModel("写作 - 文章生成 - 页面请求")
public class WriteArticleWebReq {

    @NotNull(message="[文档ID]不能为空")
    @ApiModelProperty(value = "文档ID", required = true)
    private Long docId;

    @ApiModelProperty(value = "参考文档ID")
    private List<WriteReferenceData> referenceList;
}
