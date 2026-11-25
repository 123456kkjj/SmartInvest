package com.grgbanking.wangdao.domain.param.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("模型知识库数据")
public class ModelLibraryData {

    @ApiModelProperty("库名")
    private String library;

    @ApiModelProperty("是否选中")
    private boolean selected;

}
