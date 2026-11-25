package com.grgbanking.wangdao.domain.param.write.template;

import com.grgbanking.wangdao.domain.param.file.FileUploadResult;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author huangliwen
 * @date 2025/8/20 8:24
 * @description:
 */

@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "模板上传结果")
@Data
public class WriteTemplateUploadResult extends FileUploadResult {


    @ApiModelProperty(value = "解析内容")
    private String templateContent;

}
