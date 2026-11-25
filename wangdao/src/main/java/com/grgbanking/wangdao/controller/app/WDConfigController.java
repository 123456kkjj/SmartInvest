package com.grgbanking.wangdao.controller.app;

import com.grgbanking.wangdao.base.annotation.LogOperation;
import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.domain.model.AppWdConfig;
import com.grgbanking.wangdao.domain.param.app.*;
import com.grgbanking.wangdao.service.app.IWDConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RestController
@Api(tags = "应用 - 悟道配置")
@RequestMapping("app/wd/config")
public class WDConfigController {

    @Resource
    private IWDConfigService baseService;

    @LogOperation("创建悟道配置")
    @ApiOperation(value = "创建")
    @PostMapping(value = "")
    public R<String> create(@RequestBody @Validated WDConfigSaveReq request){
        baseService.create(request);
        return R.ok();
    }

    @LogOperation("编辑悟道配置")
    @ApiOperation(value = "编辑")
    @PutMapping(value = "/{id}")
    public R<String> update(@ApiParam(name = "id", value = "主键", required = true) @PathVariable Long id,
                            @RequestBody @Validated WDConfigSaveReq request){
        baseService.updateById(id, request);
        return R.ok();
    }

    @LogOperation("删除悟道配置")
    @ApiOperation(value = "删除")
    @DeleteMapping(value = "/{id}/remove")
    public R<String> delete(@ApiParam(name = "id", value = "主键", required = true) @PathVariable Long id){
        baseService.deleteById(id);
        return R.ok();
    }

    @ApiOperation("获取模型详情")
    @GetMapping("/{id}/detail")
    public R<WDConfigDetailVO> detail(@ApiParam("主键") @PathVariable Long id){
        return R.ok(baseService.detail(id));
    }

    @ApiOperation("默认配置")
    @GetMapping("/default")
    public R<WDConfigDetailVO> defaultConfig(){
        return R.ok(baseService.defaultConfig());
    }

    @LogOperation("分页查询")
    @ApiOperation(value = "分页查询")
    @PostMapping("/pageQuery")
    public  RPage<AppWdConfig> pageQuery(@RequestBody @Validated WDConfigQueryReq request){
        return RPage.build(baseService.pageQuery(request));
    }

    @ApiOperation(value = "获取当前用户可以使用的模型列表")
    @GetMapping("/authList")
    public R<List<WDConfigSimpleVO>> authList(){
        return R.ok(baseService.authList());
    }

    @ApiOperation("获取所有模型列表")
    @GetMapping("/simpleList")
    public R<List<WDConfigSimpleVO>> simpleList(){
        return R.ok(baseService.simpleList());
    }

    @ApiOperation(value = "保存推荐问题配置", produces = APPLICATION_JSON_VALUE)
    @PostMapping("/saveRecommendQuestionConfig")
    public R<String> saveRecommendQuestionConfig(@Valid @RequestBody RecommendQuestionSaveReq req) {
        baseService.saveRecommendQuestionConfig(req);
        return R.ok();
    }

    @ApiOperation(value = "获取推荐问题配置", produces = APPLICATION_JSON_VALUE)
    @GetMapping("/getRecommendQuestionConfig/{configId}")
    public R<RecommendQuestionSaveReq> getRecommendQuestionConfig(@PathVariable("configId") Long configId) {
        return R.ok(baseService.getRecommendQuestionConfig(configId));
    }

}
