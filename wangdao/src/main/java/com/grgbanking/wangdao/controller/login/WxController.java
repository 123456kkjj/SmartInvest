package com.grgbanking.wangdao.controller.login;

import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.domain.param.apply.CreateApplyUserRequest;
import com.grgbanking.wangdao.domain.param.login.WXBindParam;
import com.grgbanking.wangdao.domain.param.login.WXBindResult;
import com.grgbanking.wangdao.domain.param.login.WXLoginParam;
import com.grgbanking.wangdao.domain.param.login.WXLoginResult;
import com.grgbanking.wangdao.domain.param.model.GetChatModelViewResponse;
import com.grgbanking.wangdao.domain.param.wx.WXPhoneInfo;
import com.grgbanking.wangdao.service.system.IApplyUserService;
import com.grgbanking.wangdao.service.chat.IChatAssistantService;
import com.grgbanking.wangdao.service.system.ILoginService;
import com.grgbanking.wangdao.service.system.IWXService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2023-08-25 10:08
 */
@Api(tags = "系统 - 微信操作")
@Slf4j
@RequestMapping("/wx")
@RestController
@RequiredArgsConstructor
public class WxController {

    private final ILoginService sysLoginService;

    private final  IWXService wxService;

    private final  IApplyUserService applyUserService;

    private final IChatAssistantService chatModelService;

    @ApiOperation("微信登录")
    @PostMapping("/wxLogin")
    public R<WXLoginResult> wxLogin(@RequestBody WXLoginParam param, HttpServletRequest request){
        WXLoginResult result = sysLoginService.wxLogin(param, request);
        return R.ok(result);
    }

    @ApiOperation("微信绑定")
    @PostMapping("/wxBind")
    public R<WXBindResult> wxBind(@RequestBody WXBindParam param, HttpServletRequest request){
        WXBindResult result = sysLoginService.wxBind(param, request);
        return R.ok(result);
    }

    @ApiOperation("获取手机信息")
    @GetMapping("/getPhoneNumber")
    public R<WXPhoneInfo> getPhoneNumber(@RequestParam String code, @RequestParam String openid){
        WXPhoneInfo phoneNumber = wxService.getPhoneNumber(code, openid);
        return R.ok(phoneNumber);
    }

    @ApiOperation(value = "新增申请用户", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE, notes = "")
    @PostMapping("/userApply")
    public R<Integer> userApply(@ApiParam(name = "request", value = "JSON 参数", required = true)
                                      @Valid @RequestBody CreateApplyUserRequest request) {
        return R.ok(applyUserService.createApplyUser(request));
    }

    @ApiOperation(value = "获取申请模型列表", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE, notes = "")
    @GetMapping("/modelApplyList")
    public R<List<GetChatModelViewResponse>> getModelApplyList(@NotBlank(message = "openid不能为空") @RequestParam String openid){
        List<GetChatModelViewResponse> resultList = chatModelService.modelApplyList(openid);
        return R.ok(resultList);
    }
}
