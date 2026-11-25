package com.grgbanking.wangdao.domain.param.user;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2023-09-01 15:50
 */
@Data
@ApiModel("修改系统用户模型权限请求")
public class SaveUserModelRequest {
    private List<Long> modelIds;
}
