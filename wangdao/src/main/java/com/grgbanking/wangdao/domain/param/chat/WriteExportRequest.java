package com.grgbanking.wangdao.domain.param.chat;

import io.swagger.annotations.ApiModel;
import lombok.Data;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2023-12-27 14:01
 */
@Data
@ApiModel("写作导出参数")
public class WriteExportRequest {
    private String title;
    private String content;
}
