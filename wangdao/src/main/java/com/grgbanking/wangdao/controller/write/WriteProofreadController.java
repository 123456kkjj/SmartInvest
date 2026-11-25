package com.grgbanking.wangdao.controller.write;

import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.domain.model.WriteProofread;
import com.grgbanking.wangdao.domain.param.write.proofread.WriteProofreadQueryReq;
import com.grgbanking.wangdao.domain.param.write.proofread.WriteProofreadSaveReq;
import com.grgbanking.wangdao.service.write.IWriteProofreadService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 *
 * @author ryan
 * @version 1.0
 * @time 2025/6/12
 */
@Slf4j
@RestController
@RequestMapping("write/proofread")
@Api(tags = "公文写作 - 校对配置")
public class WriteProofreadController {

    @Resource
    private IWriteProofreadService baseService;

    @ApiOperation("添加")
    @PostMapping("")
    public R<String> crate(@RequestBody @Valid WriteProofreadSaveReq req){
        baseService.create(req);
        return R.ok();
    }

    @ApiOperation("删除")
    @DeleteMapping("/{id}")
    public R<String> deleteSysUser(@ApiParam(name = "id", value = "主键", required = true) @PathVariable Long id){
        baseService.removeById(id);
        return R.ok();
    }

    @ApiOperation("修改")
    @PutMapping("/{id}")
    public R<String> updateSysUser(@ApiParam(name = "id", value = "主键", required = true) @PathVariable Long id,
                                   @RequestBody @Valid WriteProofreadSaveReq req) {
        baseService.updateById(id, req);
        return R.ok();
    }

    @ApiOperation("查询列表")
    @GetMapping("/list")
    public R<List<WriteProofread>> listAll() {
        return R.ok(baseService.list());
    }

    @ApiOperation("分页查询")
    @PostMapping("/pageQuery")
    public RPage<WriteProofread> pageQuery(@RequestBody @Valid WriteProofreadQueryReq req) {
        return RPage.build(baseService.pageQuery(req));
    }

}
