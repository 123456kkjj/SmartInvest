package com.grgbanking.wangdao.controller.sys;

import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.domain.param.dict.GetDictDetailResponse;
import com.grgbanking.wangdao.domain.param.dict.GetDictListRequest;
import com.grgbanking.wangdao.domain.param.dict.SaveDictRequest;
import com.grgbanking.wangdao.service.system.ISysDictService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * @author lijiheng
 */
@Api(tags = "管理 - 字典")
@RestController
@RequestMapping("/manage/sys/dict")
public class SysDictController {

    @Resource
    private ISysDictService sysDictService;

    @ApiOperation(value = "查询字典列表", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE, notes = "")
    @PostMapping("/page")
    public RPage<GetDictDetailResponse> getDictList(@ApiParam(name = "request", value = "查询参数")
                                                           @RequestBody GetDictListRequest request) {
        return RPage.build(sysDictService.getDictList(request));
    }

    @ApiOperation(value = "查询字典项列表", produces = MediaType.APPLICATION_JSON_VALUE, notes = "")
    @GetMapping("/{dictCode}/items")
    public R<List<GetDictDetailResponse>> getItemsByCode(@ApiParam(name = "dictCode", value = "查询参数")
                                                             @PathVariable String dictCode) {
        return R.ok(sysDictService.getItemsByCode(dictCode));
    }

    @ApiOperation(value = "查询字典详情", produces = MediaType.APPLICATION_JSON_VALUE, notes = "")
    @GetMapping("/{id}")
    public R<GetDictDetailResponse> getDictById(@ApiParam(name = "id", value = "字典主键", required = true)
                                                    @PathVariable Long id) {
        return R.ok(sysDictService.getDictById(id));
    }

    @ApiOperation(value = "新增字典", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE, notes = "")
    @PostMapping
    public R<Integer> createDict(@ApiParam(name = "request", value = "JSON 参数", required = true)
                                     @Valid @RequestBody SaveDictRequest request) {
        return R.ok(sysDictService.createDict(request));
    }

    @ApiOperation(value = "复制字典", produces = MediaType.APPLICATION_JSON_VALUE, notes = "")
    @PostMapping("{sourceId}/replication")
    public R<Integer> replicateDict(@ApiParam(name = "sourceId", value = "源字典主键", required = true)
                                        @PathVariable Long sourceId) {
        return R.ok(sysDictService.replicateDict(sourceId));
    }

    @ApiOperation(value = "编辑字典", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE, notes = "")
    @PutMapping("/{id}")
    public R<Integer> updateDict(@ApiParam(name = "id", value = "字典主键", required = true)
                                 @PathVariable Long id,
                                 @ApiParam(name = "request", value = "JSON 参数", required = true)
                                 @Valid @RequestBody SaveDictRequest request) {
        return R.ok(sysDictService.updateDict(id, request));
    }

    @ApiOperation(value = "删除字典", produces = MediaType.APPLICATION_JSON_VALUE, notes = "")
    @DeleteMapping(value = "/{id}")
    public R<Integer> deleteDictById(@ApiParam(name = "id", value = "字典主键", required = true)
                                         @PathVariable Long id) {
        return R.ok(sysDictService.deleteDictById(id));
    }

}
