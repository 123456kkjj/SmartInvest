package com.grgbanking.wangdao.domain.param.write.doc;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;

/**
 * 招标文件 - 投标文件模板抽取请求
 *
 * @author ryan
 */
@Data
@ApiModel("写作 - 招标文件 - 投标文件模板抽取请求")
public class BidTemplateExtractRequest {

    @NotNull(message = "[招标文件]不能为空")
    @ApiModelProperty(value = "招标文件(.docx/.doc)", required = true)
    private MultipartFile file;

    @ApiModelProperty("投标文件模板部分的起始标题关键字，不传则自动识别(如\"投标文件格式\"、\"投标文件模板\"等)")
    private String startKeyword;

    @ApiModelProperty("投标文件模板部分的结束标题关键字，不传则截取到下一章节标题或文档末尾")
    private String endKeyword;

}
