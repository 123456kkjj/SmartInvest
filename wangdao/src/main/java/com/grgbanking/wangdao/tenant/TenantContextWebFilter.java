package com.grgbanking.wangdao.tenant;

import org.apache.commons.lang3.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @author hsheng
 * @description: TODO
 * @date 2024/8/20 14:53
 */
public class TenantContextWebFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        // 设置
        Long tenantId = obtainTenantIdFromHeader(request);
        if (tenantId != null) {
            TenantContextHolder.setTenantId(tenantId);
        }
        try {
            chain.doFilter(request, response);
        } finally {
            // 清理
            TenantContextHolder.clear();
        }
    }

    /**
     * 从header头或者参数中获取租户标识
     * @param request
     * @return
     */
    private Long obtainTenantIdFromHeader(HttpServletRequest request) {
        String tenantId = request.getHeader(TenantUtils.HEADER_TENANT_ID);
        if (StringUtils.isBlank(tenantId)) {
            tenantId = request.getParameter(TenantUtils.HEADER_TENANT_ID);
        }
        return StringUtils.isNumeric(tenantId) ? Long.valueOf(tenantId) : null;
    }
}
