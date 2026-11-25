package com.grgbanking.wangdao.base.security;

import com.grgbanking.wangdao.base.security.pojo.LoginUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import static com.grgbanking.wangdao.base.constant.Constants.ANONYMOUS_USER;

/**
 * 身份验证信息
 *
 * @author ryan
 */
public class AuthenticationContextHolder {
    // 获取当前登录用户的信息
    private static final ThreadLocal<Authentication> contextHolder = new ThreadLocal<>();

    public static Authentication getContext() {
        return contextHolder.get();
    }

    public static void setContext(Authentication context) {
        contextHolder.set(context);
    }

    public static void clearContext() {
        contextHolder.remove();
    }

    /**
     * 获取当前登录用户信息
     *
     * @return
     */
    public static LoginUser getLoginUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        // 异步线程/定时任务/免认证接口(如智能体网关)无安全上下文，返回 null 由调用方降级
        if (authentication == null || authentication.getPrincipal() == null) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (ANONYMOUS_USER.equals(principal.toString())) {
            return null;
        }
        return principal instanceof LoginUser ? (LoginUser) principal : null;
    }

    /**
     * 获取当前登录用户id
     *
     * @return
     */
    public static Long getUserId() {
        return getLoginUser().getUser().getId();
    }

    /**
     * 获取当前登录用户登录名
     *
     * @return
     */
    public static String getUsername() {
        return getLoginUser().getUser().getUsername();
    }
}
