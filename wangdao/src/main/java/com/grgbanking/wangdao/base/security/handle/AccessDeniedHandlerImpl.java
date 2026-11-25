package com.grgbanking.wangdao.base.security.handle;

import com.alibaba.fastjson2.JSON;
import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.utils.ServletUtils;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 权限不足处理类
 * @author ryan
 */
@Component
public class AccessDeniedHandlerImpl implements AccessDeniedHandler {
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) throws IOException, ServletException {

        String json = JSON.toJSONString(R.fail(HttpStatus.FORBIDDEN.value(),"权限不足，请和管理员联系"));
        //处理异常
        ServletUtils.renderString(response,json);
    }
}
