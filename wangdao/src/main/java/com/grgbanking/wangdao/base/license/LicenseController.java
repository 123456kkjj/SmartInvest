package com.grgbanking.wangdao.base.license;

import com.grgbanking.wangdao.base.entity.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 授权接口（激活前可访问）。
 */
@RestController
@RequestMapping("/app/license")
@Api(tags = "授权")
@RequiredArgsConstructor
public class LicenseController {

    private final LicenseService licenseService;

    @GetMapping("/status")
    @ApiOperation("查询授权状态")
    public R<LicenseStatus> status() {
        return R.ok(licenseService.status());
    }

    @PostMapping("/activate")
    @ApiOperation("激活授权")
    public R<LicenseStatus> activate(@RequestBody LicenseActivateRequest request) {
        String code = request == null ? null : request.getCode();
        return R.ok(licenseService.activate(code));
    }
}
