package com.grgbanking.wangdao.base.license;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.PublicKey;
import java.util.Map;
import java.util.Objects;

/**
 * 授权服务：状态查询、激活、试用期管理、容错校验。
 *
 * <p>状态机：DISABLED（未启用）/ TRIAL（试用）/ ACTIVATED（已激活）/
 * EXPIRED（过期）/ INVALID（无效或不匹配）。</p>
 */
@Slf4j
@Service
public class LicenseService {

    /** 激活后容错阈值：5 因子命中 3 个即认作同一台机器 */
    public static final int MATCH_THRESHOLD = 3;

    public static final String STATE_DISABLED = "DISABLED";
    public static final String STATE_TRIAL = "TRIAL";
    public static final String STATE_ACTIVATED = "ACTIVATED";
    public static final String STATE_EXPIRED = "EXPIRED";
    public static final String STATE_INVALID = "INVALID";

    private final LicenseProperties properties;
    private final MachineCodeService machineCodeService;
    private final ResourceLoader resourceLoader;
    private final ObjectMapper objectMapper;
    private final LicenseStore store;

    private volatile PublicKey cachedPublicKey;

    public LicenseService(LicenseProperties properties,
                          MachineCodeService machineCodeService,
                          ResourceLoader resourceLoader,
                          ObjectMapper objectMapper) {
        this.properties = properties;
        this.machineCodeService = machineCodeService;
        this.resourceLoader = resourceLoader;
        this.objectMapper = objectMapper;
        this.store = new LicenseStore(properties.getDataDir(), objectMapper);
    }

    /**
     * 查询当前授权状态。
     */
    public LicenseStatus status() {
        MachineCodeInfo info = machineCodeService.info();
        LicenseStatus status = baseStatus(info);
        if (!properties.isEnabled()) {
            return fill(status, STATE_DISABLED, "授权未启用（企业版或开发环境）");
        }
        ActivationRecord record = store.readActivation();
        if (record != null) {
            return evaluateActivated(record, status, info.getFactorHashes());
        }
        return evaluateTrial(status);
    }

    /**
     * 激活：验签、校验机器码、保存激活记录。
     */
    public LicenseStatus activate(String code) {
        MachineCodeInfo info = machineCodeService.info();
        LicenseStatus status = baseStatus(info);
        if (!properties.isEnabled()) {
            return fill(status, STATE_DISABLED, "授权未启用（企业版或开发环境）");
        }
        try {
            LicensePayload payload = LicenseCodec.decode(code, publicKey(), objectMapper);
            if (!status.getMachineCode().equalsIgnoreCase(payload.getMc())) {
                return fill(status, STATE_INVALID, "激活码与本机不匹配");
            }
            long now = nowSeconds();
            if (payload.getExp() > 0 && now > payload.getExp()) {
                return fill(status, STATE_EXPIRED, "激活码已过期");
            }
            ActivationRecord record = new ActivationRecord();
            record.setCode(code.trim());
            record.setActivatedAt(now);
            record.setFactorHashes(info.getFactorHashes());
            store.saveActivation(record);
            log.info("授权激活成功：licenseId={}, customer={}", payload.getId(), payload.getCust());
            return status();
        } catch (LicenseException e) {
            return fill(status, STATE_INVALID, e.getMessage());
        } catch (Exception e) {
            log.warn("授权激活失败", e);
            return fill(status, STATE_INVALID, "激活失败，请检查激活码");
        }
    }

    private LicenseStatus evaluateActivated(ActivationRecord record, LicenseStatus status,
                                            Map<String, String> currentHashes) {
        try {
            LicensePayload payload = LicenseCodec.decode(record.getCode(), publicKey(), objectMapper);
            if (!matchHashes(record.getFactorHashes(), currentHashes, MATCH_THRESHOLD)) {
                return fill(status, STATE_INVALID, "授权与本机不匹配");
            }
            status.setCustomer(payload.getCust());
            status.setLicenseId(payload.getId());
            status.setCapabilities(payload.getCap());
            if (payload.getExp() > 0) {
                status.setExpireAt(payload.getExp());
                if (nowSeconds() > payload.getExp()) {
                    return fill(status, STATE_EXPIRED, "授权已到期");
                }
            }
            return fill(status, STATE_ACTIVATED, "已激活");
        } catch (LicenseException e) {
            return fill(status, STATE_INVALID, e.getMessage());
        } catch (Exception e) {
            log.warn("授权文件校验失败", e);
            return fill(status, STATE_INVALID, "授权文件不可用");
        }
    }

    private LicenseStatus evaluateTrial(LicenseStatus status) {
        // 试用天数为 0 表示不留试用期：首次安装即要求激活，文案不应出现“试用已到期”
        if (properties.getTrialDays() <= 0) {
            status.setTrialDaysLeft(0);
            return fill(status, STATE_EXPIRED, "软件未激活，请输入激活码");
        }
        TrialRecord trial = store.readOrCreateTrial();
        long elapsedDays = Math.max(0, (nowSeconds() - trial.getFirstStartAt()) / 86400);
        int left = properties.getTrialDays() - (int) elapsedDays;
        if (left > 0) {
            status.setTrialDaysLeft(left);
            return fill(status, STATE_TRIAL, "试用中，剩余 " + left + " 天");
        }
        status.setTrialDaysLeft(0);
        return fill(status, STATE_EXPIRED, "试用已到期，请激活");
    }

    /**
     * 容错比对：保存的因子快照与当前因子指纹命中数达到阈值即通过。
     * 有效因子少于阈值时按实际数量收敛，避免虚拟机等少因子机器永远不匹配。
     */
    public static boolean matchHashes(Map<String, String> saved, Map<String, String> current, int threshold) {
        if (saved == null || saved.isEmpty() || current == null) {
            return false;
        }
        int hit = 0;
        for (Map.Entry<String, String> entry : saved.entrySet()) {
            if (Objects.equals(entry.getValue(), current.get(entry.getKey()))) {
                hit++;
            }
        }
        int need = Math.min(Math.max(threshold, 1), saved.size());
        return hit >= need;
    }

    private LicenseStatus baseStatus(MachineCodeInfo info) {
        LicenseStatus status = new LicenseStatus();
        status.setEnabled(properties.isEnabled());
        status.setMachineCode(info.getMachineCode());
        return status;
    }

    private LicenseStatus fill(LicenseStatus status, String state, String message) {
        status.setState(state);
        status.setMessage(message);
        return status;
    }

    private PublicKey publicKey() {
        if (cachedPublicKey != null) {
            return cachedPublicKey;
        }
        synchronized (this) {
            if (cachedPublicKey != null) {
                return cachedPublicKey;
            }
            try {
                Resource resource = resourceLoader.getResource(properties.getPublicKey());
                String pem = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
                cachedPublicKey = LicenseCrypto.readPublicKey(pem);
                return cachedPublicKey;
            } catch (Exception e) {
                throw new LicenseException("授权公钥加载失败: " + e.getMessage());
            }
        }
    }

    private long nowSeconds() {
        return System.currentTimeMillis() / 1000;
    }
}
