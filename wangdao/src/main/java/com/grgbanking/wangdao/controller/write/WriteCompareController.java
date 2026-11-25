package com.grgbanking.wangdao.controller.write;

import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.domain.param.write.compare.WriteCompareDocRequest;
import com.grgbanking.wangdao.domain.param.write.compare.WriteCompareDocResponse;
import com.grgbanking.wangdao.service.write.IWriteCompareService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * @author zting5
 * @description
 * @date 2025/7/1 14:16
 * @since
 */
@RequiredArgsConstructor
@RestController
@Api(tags = "公文写作 - 对比")
@RequestMapping("write/compare")
public class WriteCompareController {


    private final IWriteCompareService writeCompareService;

    @ApiOperation(value = "文档比对", notes = "文档比对")
    @PostMapping("")
    public R<WriteCompareDocResponse> docCompare(@RequestBody WriteCompareDocRequest docRequest) {
        return R.ok(writeCompareService.docCompare(docRequest));
    }

}