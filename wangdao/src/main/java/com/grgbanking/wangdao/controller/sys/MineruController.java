package com.grgbanking.wangdao.controller.sys;

import com.grgbanking.wangdao.service.system.IMineruService;
import com.grgbanking.wangdao.service.system.MineruTask;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

/**
 * 管理 - MinerU 文档解析（官方云 API）
 * <p>
 * 接口契约与本地 MinerU 保持一致，前端仅需切换基础地址。
 */
@Api(tags = "管理 - MinerU文档解析")
@RestController
@RequestMapping("/manage/sys/mineru")
@RequiredArgsConstructor
@Slf4j
public class MineruController {

    private final IMineruService mineruService;

    @ApiOperation(value = "提交解析任务")
    @PostMapping("/tasks")
    public Map<String, Object> submit(
            @ApiParam(name = "file", value = "待解析文件", required = true)
            @RequestPart("file") MultipartFile file) {
        String taskId = mineruService.submit(file);
        Map<String, Object> result = new HashMap<>();
        result.put("task_id", taskId);
        return result;
    }

    @ApiOperation(value = "查询解析任务状态")
    @GetMapping("/tasks/{taskId}")
    public Map<String, Object> status(@PathVariable String taskId) {
        MineruTask task = mineruService.status(taskId);
        Map<String, Object> result = new HashMap<>();
        result.put("status", task.getStatus());
        result.put("error", task.getError());
        return result;
    }

    @ApiOperation(value = "获取解析结果")
    @GetMapping("/tasks/{taskId}/result")
    public Map<String, Object> result(@PathVariable String taskId) {
        return mineruService.result(taskId);
    }
}
