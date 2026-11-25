package com.grgbanking.wangdao.domain.param.write.ai;

import com.grgbanking.wangdao.base.entity.PageQueryModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("写作 - AI助手 - 请求")
public class WriteChatReq extends PageQueryModel {

    @ApiModelProperty(value = "文档ID", required = true)
    //@NotNull(message = "文档ID不能为空")
    private Long docId;

    @ApiModelProperty(value = "流水号")
    private String writeId;

    @ApiModelProperty(value = "选定文本的下文", required = true)
    private String question;

    @ApiModelProperty(value = "引用文件")
    private List<String> reference;

    @ApiModelProperty(value = "文件id")
    private Long fileId;



}
