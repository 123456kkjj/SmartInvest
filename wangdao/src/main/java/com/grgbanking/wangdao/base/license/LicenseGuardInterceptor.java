package com.grgbanking.wangdao.base.license;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;

/**
 * 未激活拦截器：仅当 {@code app.license.enabled=true} 时生效。
 *
 * <p>授权为 ACTIVATED / TRIAL / DISABLED 时放行；EXPIRED / INVALID 时拦截业务接口，
 * 返回 HTTP 403 + {@code {"code":4031,...}}，前端据此跳转激活页。</p>
 *
 * <p>激活、登录、机器码、静态资源等路径由 {@link LicenseGuardConfig#addInterceptors} 排除。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LicenseGuardInterceptor implements HandlerInterceptor {

    public static final int CODE_UNLICENSED = 4031;

    private final LicenseProperties properties;
    private final LicenseService licenseService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!properties.isEnabled()) {
            return true;
        }
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        LicenseStatus status;
        try {
            status = licenseService.status();
        } catch (Exception e) {
            log.warn("授权校验异常，拦截请求：{}", e.getMessage());
            return reject(response, LicenseService.STATE_INVALID, "授权校验失败，请检查授权配置");
        }
        String state = status == null ? null : status.getState();
        if (LicenseService.STATE_ACTIVATED.equals(state)
                || LicenseService.STATE_TRIAL.equals(state)
                || LicenseService.STATE_DISABLED.equals(state)) {
            return true;
        }
        return reject(response, state, "软件未激活或授权已过期，请先激活");
    }

    private boolean reject(HttpServletResponse response, String state, String message) throws Exception {
        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String safeState = state == null ? "UNKNOWN" : state;
        String body = "{\"code\":" + CODE_UNLICENSED
                + ",\"msg\":\"" + message + "\",\"state\":\"" + safeState + "\"}";
        response.getWriter().write(body);
        return false;
    }
}
