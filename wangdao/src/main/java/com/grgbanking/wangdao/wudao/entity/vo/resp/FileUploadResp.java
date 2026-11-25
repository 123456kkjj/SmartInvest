package com.grgbanking.wangdao.wudao.entity.vo.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @company 广州广电运通智能科技有限公司
 * @ClassName ChatListReq
 * @Description
 * @Author xiaoma
 * @Date 2025/4/30 15:37
 * @Version 1.0
 */

@Data
@ApiModel("文件上传响应参数")
public class FileUploadResp {

    @ApiModelProperty(value = "文件id", required = true)
    private Long fileId;

    @ApiModelProperty(value = "文件名称", required = true)
    private String fileName; // 用户id

    @ApiModelProperty(value = "文件路径", required = true)
    private String fileUrl;

    @ApiModelProperty(value = "文件大小", required = true)
    private Long fileSize;
}
