package com.grgbanking.wangdao.domain.param.write.doc;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@ApiModel("写作 - 文章 - 保存请求")
public class WriteDocSaveReq {

    @NotNull(message = "[文章ID]不能为空")
    @ApiModelProperty(value = "文章ID", required = true)
    private Long id;

    @ApiModelProperty(value = "文章标题")
    private String title;

    @ApiModelProperty(value = "文章内容")
    private String content;

    @ApiModelProperty("大纲")
    private String outline;

    @ApiModelProperty("招标文件文本内容")
    private String bidContent;

    @ApiModelProperty("投标文件模板文件id(MinIO)")
    private Long bidTemplateId;

}
