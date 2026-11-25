package com.grgbanking.wangdao.controller.sys;

import com.grgbanking.wangdao.domain.param.login.GetLoginLogListRequest;
import com.grgbanking.wangdao.domain.param.login.SysLoginLogModel;
import com.grgbanking.wangdao.service.system.ISysLoginLogService;
import com.grgbanking.wangdao.base.entity.RPage;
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
@RequestMapping("/manage/sys/loginLog")
@Api(tags = "管理 - 登录日志")
public class SysLoginLogController {

    @Autowired
    private ISysLoginLogService sysLoginLogService;

    @ApiOperation("登录日志分页查询")
    @PostMapping("/pageQuery")
    public RPage<SysLoginLogModel> pageQuery(@RequestBody GetLoginLogListRequest request){
        RPage<SysLoginLogModel> result = RPage.build(sysLoginLogService.pageQuery(request));
        return result;
    }

}
