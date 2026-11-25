package com.grgbanking.wangdao.domain.param.library;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@ApiModel("问答知识库导数据入结果")
@NoArgsConstructor
@AllArgsConstructor
@Data
public class ImportChatLibraryResponse {

    @ApiModelProperty("处理时长")
    private String time;
    @ApiModelProperty("导入数据")
    private List<ImportChatLibraryDTO> dataList;
    @ApiModelProperty("错误信息")
    private List<Map<String, Object>> error;
}
