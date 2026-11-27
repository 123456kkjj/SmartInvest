package com.grgbanking.wangdao.base.license;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.DefaultResourceLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 授权端到端测试：签发 → 激活 → 状态 → 容错/防篡改/到期。
 */
class LicenseServiceTest {

    private static KeyPair keyPair;
    private static Path dir;
    private static MachineCodeService machineCodeService;

    @BeforeAll
    static void setup() throws Exception {
        keyPair = LicenseCrypto.generateKeyPair();
        dir = Files.createTempDirectory("license-test");
        Files.write(dir.resolve("public.pem"),
                LicenseCrypto.toPublicPem(keyPair.getPublic()).getBytes(StandardCharsets.UTF_8));
        machineCodeService = new MachineCodeService();
    }

    private LicenseService service() {
        try {
            LicenseProperties props = new LicenseProperties();
            props.setEnabled(true);
            props.setPublicKey("file:" + dir.resolve("public.pem").toAbsolutePath());
            // 每个用例独立数据目录，避免激活记录互相污染
            props.setDataDir(Files.createTempDirectory("license-data").toString());
            props.setTrialDays(7);
            return new LicenseService(props, machineCodeService, new DefaultResourceLoader(), new ObjectMapper());
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private String issue(String machineCode, int days, String id, String customer) throws Exception {
        long now = System.currentTimeMillis() / 1000;
        LicensePayload payload = new LicensePayload();
        payload.setId(id);
        payload.setCust(customer);
        payload.setMc(machineCode);
        payload.setIat(now);
        payload.setExp(days > 0 ? now + days * 86400L : 0L);
        payload.setCap(Arrays.asList("BASE"));
        return LicenseCodec.encode(payload, keyPair.getPrivate(), new ObjectMapper());
    }

    @Test
    void trialThenActivateThenActivated() throws Exception {
        LicenseService service = service();

        LicenseStatus trial = service.status();
        assertEquals(LicenseService.STATE_TRIAL, trial.getState());
        assertEquals(7, trial.getTrialDaysLeft());

        String code = issue(trial.getMachineCode(), 0, "LIC-TEST", "测试客户");
        LicenseStatus activated = service.activate(code);
        assertEquals(LicenseService.STATE_ACTIVATED, activated.getState(), activated.getMessage());

        LicenseStatus status = service.status();
        assertEquals(LicenseService.STATE_ACTIVATED, status.getState());
        assertEquals("测试客户", status.getCustomer());
        assertEquals("LIC-TEST", status.getLicenseId());
    }

    @Test
    void rejectWrongMachine() throws Exception {
        LicenseService service = service();
        String code = issue("AAAA-BBBB-CCCC-DDDD-EEEE", 0, "LIC-WRONG", "错误机器");
        LicenseStatus status = service.activate(code);
        assertEquals(LicenseService.STATE_INVALID, status.getState());
    }

    @Test
    void rejectTamperedCode() throws Exception {
        LicenseService service = service();
        String code = issue(service.status().getMachineCode(), 0, "LIC-TAMPER", "篡改");
        String tampered = code.substring(0, code.length() - 3) + "abc";
        LicenseStatus status = service.activate(tampered);
        assertEquals(LicenseService.STATE_INVALID, status.getState());
    }

    @Test
    void rejectExpiredCode() throws Exception {
        LicenseService service = service();
        long now = System.currentTimeMillis() / 1000;
        LicensePayload payload = new LicensePayload();
        payload.setId("LIC-EXPIRED");
        payload.setMc(service.status().getMachineCode());
        payload.setIat(now - 86400 * 10);
        payload.setExp(now - 86400);
        String code = LicenseCodec.encode(payload, keyPair.getPrivate(), new ObjectMapper());
        LicenseStatus status = service.activate(code);
        assertEquals(LicenseService.STATE_EXPIRED, status.getState());
    }

    @Test
    void hashFaultTolerance() {
        Map<String, String> saved = new HashMap<>();
        saved.put("a", "1");
        saved.put("b", "2");
        saved.put("c", "3");
        saved.put("d", "4");
        saved.put("e", "5");

        Map<String, String> current = new HashMap<>();
        current.put("a", "1");
        current.put("b", "2");
        current.put("c", "3");
        current.put("d", "X");
        current.put("e", "Y");
        assertTrue(LicenseService.matchHashes(saved, current, 3), "5 中命中 3 应通过");

        current.put("c", "X");
        assertFalse(LicenseService.matchHashes(saved, current, 3), "5 中命中 2 应失败");
    }

    @Test
    void hashFewFactorsConverge() {
        Map<String, String> saved = new HashMap<>();
        saved.put("a", "1");
        saved.put("b", "2");
        Map<String, String> current = new HashMap<>();
        current.put("a", "1");
        current.put("b", "2");
        assertTrue(LicenseService.matchHashes(saved, current, 3), "仅有 2 个因子时阈值收敛为 2");
    }
}
