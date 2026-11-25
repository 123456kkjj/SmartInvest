package com.grgbanking.wangdao.domain.param.write.ai;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Objects;

@Data
@ApiModel("写作 - 参考文档 - 数据")
public class WriteReferenceData {

    @ApiModelProperty(value = "类型（默认本地）1-我的文档 2-素材 3-范文 4-本地 5-范文智能推荐", required = true)
    private Integer type;

    @ApiModelProperty(value = "参考文档的ID", required = true)
    private Long referenceId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WriteReferenceData that = (WriteReferenceData) o;
        return Objects.equals(type, that.type) &&
                Objects.equals(referenceId, that.referenceId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, referenceId);
    }
}
