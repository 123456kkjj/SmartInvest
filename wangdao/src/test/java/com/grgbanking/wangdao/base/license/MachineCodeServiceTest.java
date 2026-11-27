package com.grgbanking.wangdao.base.license;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 机器码采集 POC 验证：在本机跑通采集与机器码生成。
 */
class MachineCodeServiceTest {

    @Test
    void collectAndGenerate() {
        MachineCodeService service = new MachineCodeService();
        MachineCodeInfo info = service.info();

        System.out.println("platform    = " + info.getPlatform());
        System.out.println("machineCode = " + info.getMachineCode());
        System.out.println("factors     = " + info.getFactors());
        System.out.println("hashes      = " + info.getFactorHashes());

        assertNotNull(info.getMachineCode());
        assertFalse(info.getMachineCode().isEmpty(), "机器码不应为空");
        assertFalse(info.getFactorHashes().isEmpty(), "至少应采集到一个硬件因子");
        assertTrue(service.matches(info.getFactorHashes(), MachineCodeService.DEFAULT_THRESHOLD),
                "同一台机器的因子快照应匹配通过");
    }
}
