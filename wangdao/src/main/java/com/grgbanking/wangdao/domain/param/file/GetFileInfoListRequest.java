package com.grgbanking.wangdao.domain.param.file;

import com.grgbanking.wangdao.base.entity.PageQueryModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @author ljh
 * @date   2023/03/30
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "GetFileInfoListRequest", description = "文件信息列表分页查询参数")
public class GetFileInfoListRequest extends PageQueryModel {

    @ApiModelProperty(value = "文件id列表")
    private List<Long> idList;

    @ApiModelProperty(value = "文件名称")
    private String fileName;
}
