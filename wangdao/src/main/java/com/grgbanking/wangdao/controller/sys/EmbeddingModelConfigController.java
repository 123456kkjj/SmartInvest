package com.grgbanking.wangdao.controller.sys;

import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.domain.param.model.EmbeddingModelConfigResponse;
import com.grgbanking.wangdao.domain.param.model.SaveEmbeddingModelConfigRequest;
import com.grgbanking.wangdao.service.system.IEmbeddingModelConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
@Api(tags = "系统管理 - Embedding 模型配置")
@RequestMapping("/agent/embedding-model-config")
public class EmbeddingModelConfigController {

    @Resource
    private IEmbeddingModelConfigService modelConfigService;

    @ApiOperation("Embedding配置列表")
    @GetMapping("/list")
    public R<List<EmbeddingModelConfigResponse>> list() {
        return R.ok(modelConfigService.listConfigs());
    }

    @ApiOperation("Embedding配置详情")
    @GetMapping("/{id}")
    public R<EmbeddingModelConfigResponse> detail(@PathVariable Long id) {
        return R.ok(modelConfigService.detail(id));
    }

    @ApiOperation("新增Embedding配置")
    @PostMapping
    public R<Void> create(@RequestBody @Validated SaveEmbeddingModelConfigRequest request) {
        modelConfigService.create(request);
        return R.ok();
    }

    @ApiOperation("编辑Embedding配置")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id,
                          @RequestBody @Validated SaveEmbeddingModelConfigRequest request) {
        modelConfigService.updateById(id, request);
        return R.ok();
    }

    @ApiOperation("删除Embedding配置")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        modelConfigService.deleteById(id);
        return R.ok();
    }

    @ApiOperation("启用Embedding配置")
    @PutMapping("/{id}/enable")
    public R<Void> enable(@PathVariable Long id) {
        modelConfigService.enable(id);
        return R.ok();
    }

    @ApiOperation("停用Embedding配置")
    @PutMapping("/{id}/disable")
    public R<Void> disable(@PathVariable Long id) {
        modelConfigService.disable(id);
        return R.ok();
    }

    @ApiOperation("测试Embedding连接")
    @PostMapping("/{id}/test")
    public R<String> test(@PathVariable Long id) {
        modelConfigService.testConnection(id);
        return R.ok("连接成功");
    }
}
