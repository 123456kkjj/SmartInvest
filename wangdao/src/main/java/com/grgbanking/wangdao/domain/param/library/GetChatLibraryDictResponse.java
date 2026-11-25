package com.grgbanking.wangdao.domain.param.library;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@ApiModel(value = "GetChatLibraryDictResponse", description = "问答知识库数据字典响应")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetChatLibraryDictResponse {

    @ApiModelProperty("所属数据库字典")
    private List<String> dataFromDict;

    @ApiModelProperty("所属类别字典")
    private List<String> dataCategoryDict;

    @ApiModelProperty("发布单位字典")
    private List<String> publishOrgDict;

}
