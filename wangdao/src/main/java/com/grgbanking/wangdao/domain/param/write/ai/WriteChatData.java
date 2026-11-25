package com.grgbanking.wangdao.domain.param.write.ai;

import com.grgbanking.wangdao.domain.param.file.GetFileInfoDetailResponse;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@ApiModel("写作聊天数据")
@Data
@NoArgsConstructor
public class WriteChatData implements Serializable {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("文档ID")
    private Long docId;

    @ApiModelProperty(value = "流水号")
    private String chatNo;

    @ApiModelProperty("聊天类型： 1-AI助手")
    private Integer type;

    @ApiModelProperty("用户提问内容")
    private String question;

    @ApiModelProperty("AI回答内容")
    private String answer;

    @ApiModelProperty("引用文件内容")
    private List<String> reference;

    @ApiModelProperty("文件id，用逗号分割")
    private List<String> fileId;

    @ApiModelProperty("文件信息")
    private List<GetFileInfoDetailResponse> fileInfo;

}
