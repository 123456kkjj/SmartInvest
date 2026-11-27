package com.grgbanking.wangdao.base.license;

import com.grgbanking.wangdao.base.entity.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 机器码接口（激活前可访问，用于生成激活码）。
 *
 * <p>POC：返回机器码 + 因子明细；正式版仅下发 machineCode。</p>
 */
@RestController
@RequestMapping("/app")
@Api(tags = "机器码")
@RequiredArgsConstructor
public class MachineCodeController {

    private final MachineCodeService machineCodeService;

    @GetMapping("/machine-code")
    @ApiOperation("获取本机机器码")
    public R<MachineCodeInfo> machineCode() {
        return R.ok(machineCodeService.info());
    }
}
