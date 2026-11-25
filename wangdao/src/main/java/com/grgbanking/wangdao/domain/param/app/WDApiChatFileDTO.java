package com.grgbanking.wangdao.domain.param.app;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @company 广州广电运通智能科技有限公司
 * @ClassName FileInfoDto
 * @Description
 * @Author xiaoma
 * @Date 2025/5/26 11:12
 * @Version 1.0
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class WDApiChatFileDTO {

    @ApiModelProperty(value = "文件id", required = true)
    private Long file_id;

    @ApiModelProperty(value = "文件名称", required = true)
    private String file_name; // 用户id

    @ApiModelProperty(value = "文件路径", required = true)
    private String file_url;
}
