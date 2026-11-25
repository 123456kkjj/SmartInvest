package com.grgbanking.wangdao.controller.sys;

import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.domain.model.SysLogOperation;
import com.grgbanking.wangdao.domain.param.log.GetOperationLogListRequest;
import com.grgbanking.wangdao.service.system.ISysLogOperationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@RestController
@RequestMapping("/manage/sys/operationLog")
@Api(tags = "管理 - 操作日志")
public class SysOperationLogController {

    @Autowired
    private ISysLogOperationService baseService;

    @ApiOperation("分页")
    @PostMapping("/pageQuery")
    public RPage<SysLogOperation> pageQuery(@RequestBody GetOperationLogListRequest request){
        RPage<SysLogOperation> result = RPage.build(baseService.pageQuery(request));
        return result;
    }

}
