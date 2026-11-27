package com.grgbanking.wangdao.base.config;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * 个人版形态守卫：拦截后台管理类接口，放行业务依赖接口。
 *
 * <p>仅当 {@code app.mode=personal} 时生效；企业版完全放行。
 * 采用集中式白名单/黑名单，避免在各个 Controller 上散落形态判断。</p>
 */
@Component
@RequiredArgsConstructor
public class PersonalModeGuardInterceptor implements HandlerInterceptor {

    private final AppProperties appProperties;

    /** 个人版不开放的后台管理接口前缀 */
    private static final List<String> BLOCK_PREFIXES = Arrays.asList(
            "/manage/sys/user",
            "/manage/sys/role",
            "/system/menu",
            "/manage/sys/dict",
            "/manage/sys/config",
            "/manage/sys/operationLog",
            "/manage/sys/loginLog",
            "/manage/sys/watermark",
            "/manage/sys/apply"
    );

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 企业版、CORS 预检请求直接放行
        if (appProperties == null || !appProperties.personalMode()
                || "OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String path = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isEmpty() && path.startsWith(contextPath)) {
            path = path.substring(contextPath.length());
        }

        if (isBusinessAllowed(path) || !isManagementBlocked(path)) {
            return true;
        }

        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("{\"code\":403,\"msg\":\"当前为个人版，不开放后台管理功能\"}");
        return false;
    }

    /**
     * 个人版业务依赖的接口：即使命中管理前缀也必须放行。
     */
    private boolean isBusinessAllowed(String path) {
        // 当前用户、修改密码、用户列表（业务页面选择用户）
        if ("/manage/sys/user/current".equals(path)
                || "/manage/sys/user/updatePassword".equals(path)
                || "/manage/sys/user/listAll".equals(path)) {
            return true;
        }
        // 字典项读取：业务下拉框依赖
        if (path.startsWith("/manage/sys/dict/") && path.endsWith("/items")) {
            return true;
        }
        // 水印配置读取：登录后业务页面展示水印
        if ("/manage/sys/watermark/getSetting".equals(path)) {
            return true;
        }
        return false;
    }

    private boolean isManagementBlocked(String path) {
        // 文件管理列表查询（个人版不开放文件管理；上传/下载/详情/删除仍放行）
        if ("/manage/sys/files/pageQuery".equals(path)
                || "/manage/sys/files/getByIdList".equals(path)) {
            return true;
        }
        for (String prefix : BLOCK_PREFIXES) {
            if (path.equals(prefix) || path.startsWith(prefix + "/")) {
                return true;
            }
        }
        return false;
    }
}
