package com.grgbanking.wangdao.domain.param.library;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@ApiModel(value = "GetChatLibraryListResponse", description = "问答知识库列表响应")
@Data
@NoArgsConstructor
public class GetChatLibraryListResponse {

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("模型主键")
    private Long modelId;

    @ApiModelProperty("所属库")
    private String dataFrom;

    @ApiModelProperty("所属类别")
    private String dataCategory;

    @ApiModelProperty("文件名")
    private String fileName;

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
