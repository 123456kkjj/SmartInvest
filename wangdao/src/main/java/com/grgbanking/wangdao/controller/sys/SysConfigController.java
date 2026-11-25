package com.grgbanking.wangdao.controller.sys;

import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.domain.model.SysConfig;
import com.grgbanking.wangdao.domain.param.config.PageQuerySysConfig;
import com.grgbanking.wangdao.domain.param.config.SysConfigSaveRequest;
import com.grgbanking.wangdao.service.system.ISysConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Api(tags = "管理 - 系统配置")
@RestController
@RequestMapping("/manage/sys/config")
public class SysConfigController {

    @Autowired
    private ISysConfigService sysConfigService;

    @ApiOperation("获取系统参数列表")
    @GetMapping("/list")
    public R<List<SysConfig>> getList() {
        List<SysConfig> list = sysConfigService.queryList(new PageQuerySysConfig());
        return R.ok(list);
    }

    @ApiOperation("获取系统参数列表")
    @PostMapping("/page")
    public RPage<SysConfig> getPage(@Valid @RequestBody PageQuerySysConfig pageQuerySysConfig) {
        return RPage.build(sysConfigService.pageQuery(pageQuerySysConfig));
    }

    @ApiOperation("新增系统参数")
    @PostMapping("")
    public R<String> createSysConfig(@Valid @RequestBody SysConfigSaveRequest sysConfig) {
        sysConfigService.createSysConfig(sysConfig);
        return R.ok();
    }

    @ApiOperation("修改系统参数")
    @PutMapping("/{id}")
    public R<String> updateSysConfig(@PathVariable("id")Long id, @Valid @RequestBody SysConfigSaveRequest sysConfig) {
        sysConfigService.updateSysConfig(id, sysConfig);
        return R.ok();
    }

    @ApiOperation("删除系统参数")
    @DeleteMapping("/{id}")
    public R<String> deleteSysConfig(@PathVariable("id")Long id) {
        sysConfigService.deleteSysConfigById(id);
        return R.ok();
    }
}
