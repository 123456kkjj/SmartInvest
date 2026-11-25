package com.grgbanking.wangdao.controller.support;

import com.grgbanking.wangdao.base.constant.SysConfigTypeEnum;
import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.domain.param.config.SysConfigViewResp;
import com.grgbanking.wangdao.domain.param.dict.GetDictDetailResponse;
import com.grgbanking.wangdao.domain.param.log.OperationLogSaveRequest;
import com.grgbanking.wangdao.service.system.ISysConfigService;
import com.grgbanking.wangdao.service.system.ISysDictService;
import com.grgbanking.wangdao.service.system.ISysFileInfoService;
import com.grgbanking.wangdao.service.system.ISysFileParserService;
import com.grgbanking.wangdao.service.system.ISysLogOperationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.HandlerMapping;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2023-06-27 18:15
 */
@Slf4j
@Api(tags = "扩展")
@Controller
public class NoSecurityController {
    @javax.annotation.Resource
    private ISysFileInfoService fileInfoService;

    @javax.annotation.Resource
    private ISysLogOperationService logOperationService;
    @javax.annotation.Resource
    private ISysDictService sysDictService;
    @javax.annotation.Resource
    private ISysFileParserService fileParserService;
    @javax.annotation.Resource
    private ISysConfigService sysConfigService;

    @ApiOperation("获取本地图片")
    @GetMapping(value = "/image/**")
    public R<String> getImage(HttpServletRequest request) {

        String requestURI = (String) request.getAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE);
        String filepath = requestURI.replaceFirst("/image", "");

        String fileName = filepath.substring(filepath.lastIndexOf("/")+1);
        System.out.println("filepath: " + filepath);
        System.out.println("fileName: " + fileName);
        return R.ok();
    }

    @ApiOperation("minio图片")
    @GetMapping("/minio/{bucketName}/{filename}")
    public ResponseEntity<InputStreamResource> getRemoteFile(@PathVariable String bucketName, @PathVariable String filename,
                                                  @RequestParam(required = false, defaultValue = "false") boolean inline) {
        // 与其它服务一致：委托文件服务经带鉴权的 S3 客户端（amazonS3.getObject）读取，不走匿名 HTTP，不依赖桶的匿名读策略
        return fileInfoService.getFileInputStreamByBucketAndKey(bucketName, filename, inline);
    }

    @ApiOperation("前端日志")
    @PostMapping("/viewLog")
    @ResponseBody
    public R<Boolean> viewLog(@RequestBody OperationLogSaveRequest request){
        try {
            request.setRemark("前端日志");
            logOperationService.create(request);
            return R.ok(Boolean.TRUE);
        } catch (Exception e) {
            return R.ok(Boolean.FALSE, e.getMessage());
        }
    }

    @ApiOperation(value = "查询字典项列表")
    @GetMapping("/dict/items")
    @ResponseBody
    public R<List<GetDictDetailResponse>> getItemsByCode(@ApiParam(name = "dictCode", value = "字典编码")
                                                         @RequestParam String dictCode) {
        return R.ok(sysDictService.getItemsByCode(dictCode));
    }

    @ApiOperation(value = "查询公共参数列表（只支持非系统参数）")
    @GetMapping("/sys-config/items")
    @ResponseBody
    public R< List<SysConfigViewResp>> sysConfigItems(@ApiParam(name = "paramCode", value = "参数编码")
                                                         @RequestParam(required = false) String paramCode) {
        return R.ok(sysConfigService.queryByType(SysConfigTypeEnum.NOT_SYSTEM.getCode(), paramCode));
    }

    @ApiOperation(value = "文件解析回调结果")
    @PostMapping("/parser/callback")
    @ResponseBody
    public R<String> parserCallback(@RequestBody String json) {
        fileParserService.asyncCallback(json);
        return R.ok();
    }
}
