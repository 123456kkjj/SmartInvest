package com.grgbanking.wangdao.domain.param.library;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@ApiModel(value = "SaveChatLibraryRequest", description = "问答知识库创建参数")
@Data
@NoArgsConstructor
public class SaveChatLibraryRequest {

    @NotNull(message = "请指定模型")
    @ApiModelProperty("模型主键")
    private Long modelId;

    @NotBlank(message = "[所属库]不能为空")
    @ApiModelProperty("所属库")
    private String dataFrom;

    @NotBlank(message = "[所属类别]不能为空")
    @ApiModelProperty("所属类别")
    private String dataCategory;

    @NotBlank(message = "[文件名]不能为空")
    @ApiModelProperty("文件名")
    private String fileName;

    @NotBlank(message = "[文件地址]不能为空")
    @ApiModelProperty("文件地址")
    private String fileUrl;

    @ApiModelProperty("发布单位")
    private String publishOrg;

    @ApiModelProperty("发布时间")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate publishDate;

    @ApiModelProperty("备注")
    private String remark;

}
