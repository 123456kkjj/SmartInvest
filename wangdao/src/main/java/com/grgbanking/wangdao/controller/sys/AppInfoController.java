package com.grgbanking.wangdao.controller.sys;

import com.grgbanking.wangdao.base.config.AppProperties;
import com.grgbanking.wangdao.base.entity.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 应用基础信息
 */
@RestController
@RequestMapping("/app")
@Api(tags = "应用基础信息")
@RequiredArgsConstructor
public class AppInfoController {

    private final AppProperties appProperties;

    /**
     * 当前部署形态，前端据此裁剪后台管理入口
     */
    @GetMapping("/info")
    @ApiOperation("获取应用部署形态")
    public R<Map<String, Object>> info() {
        Map<String, Object> data = new LinkedHashMap<>(2);
        data.put("mode", appProperties.getMode());
        data.put("capabilities", appProperties.capabilities());
        return R.ok(data);
    }
}
