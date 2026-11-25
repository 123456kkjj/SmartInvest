package com.grgbanking.wangdao.domain.param.write.doc;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 投标文件模板抽取结果(已存入MinIO)
 *
 * @author ryan
 */
@Data
@AllArgsConstructor
@ApiModel("写作 - 招标文件 - 投标文件模板抽取结果")
public class BidTemplateExtractResult {

    @ApiModelProperty("文件id(MinIO)")
    private Long fileId;

    @ApiModelProperty("文件名(按源文件重命名, .docx)")
    private String fileName;

    @ApiModelProperty("文件URL")
    private String fileUrl;

    @ApiModelProperty("文件完整地址")
    private String fullUrl;

}
