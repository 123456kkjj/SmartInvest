package com.grgbanking.wangdao.base.license;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 未激活拦截器测试：按授权状态放行/拦截。
 */
class LicenseGuardInterceptorTest {

    /** 用匿名子类固定授权状态，避免依赖真实机器码与文件。 */
    private LicenseGuardInterceptor interceptor(boolean enabled, String state) throws Exception {
        LicenseProperties props = new LicenseProperties();
        props.setEnabled(enabled);
        props.setDataDir(Files.createTempDirectory("license-guard").toString());
        LicenseService service = new LicenseService(
                props, new MachineCodeService(), new DefaultResourceLoader(), new ObjectMapper()) {
            @Override
            public LicenseStatus status() {
                LicenseStatus status = new LicenseStatus();
                status.setState(state);
                return status;
            }
        };
        return new LicenseGuardInterceptor(props, service);
    }

    private boolean preHandle(LicenseGuardInterceptor interceptor, MockHttpServletResponse response) throws Exception {
        return interceptor.preHandle(new MockHttpServletRequest("GET", "/manage/sys/user/pageQuery"), response, null);
    }

    @Test
    void disabledPasses() throws Exception {
        assertTrue(preHandle(interceptor(false, LicenseService.STATE_EXPIRED), new MockHttpServletResponse()));
    }

    @Test
    void activatedPasses() throws Exception {
        assertTrue(preHandle(interceptor(true, LicenseService.STATE_ACTIVATED), new MockHttpServletResponse()));
    }

    @Test
    void trialPasses() throws Exception {
        assertTrue(preHandle(interceptor(true, LicenseService.STATE_TRIAL), new MockHttpServletResponse()));
    }

    @Test
    void expiredBlocked() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        assertFalse(preHandle(interceptor(true, LicenseService.STATE_EXPIRED), response));
        assertEquals(403, response.getStatus());
        assertTrue(response.getContentAsString().contains("\"code\":4031"));
    }

    @Test
    void invalidBlocked() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        assertFalse(preHandle(interceptor(true, LicenseService.STATE_INVALID), response));
        assertEquals(403, response.getStatus());
    }

    @Test
    void optionsPasses() throws Exception {
        LicenseGuardInterceptor interceptor = interceptor(true, LicenseService.STATE_EXPIRED);
        MockHttpServletRequest request = new MockHttpServletRequest("OPTIONS", "/manage/sys/user/pageQuery");
        assertTrue(interceptor.preHandle(request, new MockHttpServletResponse(), null));
    }
}
