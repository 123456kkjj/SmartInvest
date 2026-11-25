package com.grgbanking.wangdao.controller.support;

import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.server.sse.SseServer;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.servlet.http.HttpServletRequest;

/**
 * @author hsheng
 * @description: TODO
 * @date 2023/8/31 9:47
 */
@RestController
@Api(tags = "组件 - SSE")
@RequestMapping("/sse")
public class SseController {

    /**
     * 创建SSE连接，一般取登录用户账号作为 clientId。分组的话需要约定 clientId的格式。
     * 它返回一个SseEmitter实例，这时候连接就已经创建了.
     * @return
     */
    @ApiOperation(value = "创建SSE连接", produces = MediaType.TEXT_EVENT_STREAM_VALUE, notes = "")
    @GetMapping("/connect/{clientId}")
    public SseEmitter connect(@ApiParam(name = "clientId", value = "客户端id") @PathVariable String clientId, HttpServletRequest request) {
        /*String token = request.getParameter("token");
        if (!StringUtils.hasLength(token)) {
            throw new RuntimeException("token不能为空");
        }*/
        return SseServer.createConnect(clientId);
    }

    /**
     * 创建SSE连接，一般取登录用户账号作为 clientId。分组的话需要约定 clientId的格式。
     * 它返回一个SseEmitter实例，这时候连接就已经创建了.
     * @return
     */
    @ApiOperation(value = "断开SSE连接", produces = MediaType.TEXT_EVENT_STREAM_VALUE, notes = "")
    @GetMapping("/disconnect/{clientId}")
    public R<String> disconnect(@ApiParam(name = "clientId", value = "客户端id") @PathVariable String clientId) {
        SseServer.removeClientId(clientId);
        return R.ok();
    }
}
