package com.grgbanking.wangdao.domain.param.write.compare;

import com.grgbanking.wangdao.base.annotation.EnumValue;
import com.grgbanking.wangdao.domain.param.enums.DocTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zting5
 * @description
 * @date 2025/7/2 14:26
 * @since
 */
@Data
@ApiModel("文档对比请求对象")
public class WriteCompareDocRequest {

    @ApiModelProperty("源文档")
    private DocType sourceDoc;
    @ApiModelProperty("目标文档")
    private DocType targetDoc;

    @Data
    public class DocType {
        @ApiModelProperty("文档分类")
        @EnumValue(enumClass = DocTypeEnum.class, keyColumn = "code")
        private Integer type;
        @ApiModelProperty("文档id")
        private Long id;
    }

}