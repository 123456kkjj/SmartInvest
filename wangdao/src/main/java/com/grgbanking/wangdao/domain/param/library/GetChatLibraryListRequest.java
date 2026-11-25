package com.grgbanking.wangdao.domain.param.library;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.grgbanking.wangdao.base.entity.PageQueryModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@ApiModel(value = "GetChatLibraryListRequest", description = "问答知识库查询参数")
@Data
@NoArgsConstructor
public class GetChatLibraryListRequest extends PageQueryModel {

    @ApiModelProperty("模型主键")
    private Long modelId;

    @ApiModelProperty("上级模型主键")
    private Long parentId;

    @ApiModelProperty("所属库")
    private String dataFrom;

    @ApiModelProperty("所属类别")
    private String dataCategory;

    @ApiModelProperty("文件名")
    private String fileName;

    @ApiModelProperty("发布单位")
    private String publishOrg;

    @ApiModelProperty("发布时间开始")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate publishDateBegin;

    @ApiModelProperty("发布时间结束")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate publishDateEnd;
}
