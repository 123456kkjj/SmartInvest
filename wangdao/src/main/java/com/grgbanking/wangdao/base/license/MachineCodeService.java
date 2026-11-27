package com.grgbanking.wangdao.base.license;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.NetworkInterface;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 机器码采集与容错比对（P0 POC）。
 *
 * <p>采集多个硬件因子，各自做哈希后生成一个稳定的机器码；激活时保存因子指纹快照，
 * 校验时按“命中因子数 ≥ 阈值”判定是否同一台机器，避免换网卡/虚拟机导致误锁。</p>
 *
 * <p>因子来源（Windows）：</p>
 * <ul>
 *   <li>machineGuid：注册表 {@code HKLM\SOFTWARE\Microsoft\Cryptography\MachineGuid}（最稳定）</li>
 *   <li>baseboard：主板序列号</li>
 *   <li>cpu：CPU ProcessorId</li>
 *   <li>disk：系统盘（Index=0）序列号</li>
 *   <li>mac：主网卡 MAC（Java 原生）</li>
 * </ul>
 */
@Slf4j
@Service
public class MachineCodeService {

    /** 硬件厂商常见占位值，视为无效 */
    private static final Set<String> INVALID_VALUES = new HashSet<>(Arrays.asList(
            "", "none", "null", "unknown", "0", "00000000", "default string",
            "to be filled by o.e.m.", "system serial number", "not specified",
            "not available", "no asset tag", "empty", "o.e.m."
    ));

    /** 默认容错阈值：5 个因子中命中 3 个即认作同一台机器 */
    public static final int DEFAULT_THRESHOLD = 3;

    /**
     * 采集并生成机器码信息。
     */
    private volatile MachineCodeInfo cachedInfo;

    public MachineCodeInfo info() {
        if (cachedInfo != null) {
            return cachedInfo;
        }
        synchronized (this) {
            if (cachedInfo == null) {
                cachedInfo = doInfo();
            }
            return cachedInfo;
        }
    }

    private MachineCodeInfo doInfo() {
        Map<String, String> raw = collectFactors();
        Map<String, String> hashes = new LinkedHashMap<>();
        raw.forEach((key, value) -> hashes.put(key, sha256Hex(value).substring(0, 16)));

        MachineCodeInfo info = new MachineCodeInfo();
        info.setMachineCode(buildMachineCode(hashes));
        info.setPlatform(System.getProperty("os.name"));
        info.setFactors(raw);
        info.setFactorHashes(hashes);
        return info;
    }

    /**
     * 采集当前机器的硬件因子（只保留有效值）。
     */
    public Map<String, String> collectFactors() {
        Map<String, String> factors = new LinkedHashMap<>();
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (os.contains("win")) {
            putIfValid(factors, "machineGuid", parseRegValue(
                    exec("reg", "query", "HKLM\\SOFTWARE\\Microsoft\\Cryptography", "/v", "MachineGuid")));
            putIfValid(factors, "baseboard", execPs("(Get-CimInstance Win32_BaseBoard).SerialNumber"));
            putIfValid(factors, "cpu", execPs("(Get-CimInstance Win32_Processor).ProcessorId"));
            putIfValid(factors, "disk", execPs(
                    "(Get-CimInstance Win32_DiskDrive | Where-Object {$_.Index -eq 0}).SerialNumber"));
        } else if (os.contains("mac")) {
            // macOS：IOPlatformUUID（唯一）、整机序列号、启动盘 Volume UUID、芯片型号
            String ioreg = exec("ioreg", "-rd1", "-c", "IOPlatformExpertDevice");
            putIfValid(factors, "machineGuid", matchQuoted(ioreg, "IOPlatformUUID"));
            String hardware = exec("system_profiler", "SPHardwareDataType");
            putIfValid(factors, "baseboard", parseColonValue(hardware, "Serial Number (system)"));
            String cpu = parseColonValue(hardware, "Chip");
            if (cpu.isEmpty()) {
                cpu = parseColonValue(hardware, "Processor Name");
            }
            putIfValid(factors, "cpu", cpu);
            putIfValid(factors, "disk", parseColonValue(exec("diskutil", "info", "/"), "Volume UUID"));
        }
        putIfValid(factors, "mac", primaryMac());
        return factors;
    }

    /**
     * 容错校验：{@code savedHashes} 为激活时保存的因子指纹快照。
     *
     * @param savedHashes 激活时保存的 {因子名: 指纹}
     * @param threshold   命中阈值，建议 {@link #DEFAULT_THRESHOLD}
     * @return 命中数达到阈值返回 true
     */
    public boolean matches(Map<String, String> savedHashes, int threshold) {
        if (savedHashes == null || savedHashes.isEmpty()) {
            return false;
        }
        Map<String, String> current = collectHashes();
        int hit = 0;
        for (Map.Entry<String, String> entry : savedHashes.entrySet()) {
            String cur = current.get(entry.getKey());
            if (cur != null && cur.equals(entry.getValue())) {
                hit++;
            }
        }
        int need = threshold <= 0 ? DEFAULT_THRESHOLD : threshold;
        // 有效因子不足阈值时按实际保存因子数收敛，避免虚拟机等少因子机器永远无法匹配
        need = Math.min(need, savedHashes.size());
        log.debug("机器码容错比对：命中 {}/{}，阈值 {}", hit, savedHashes.size(), need);
        return hit >= need;
    }

    /**
     * 仅采集因子指纹（不返回原始序列号）。
     */
    public Map<String, String> collectHashes() {
        Map<String, String> hashes = new LinkedHashMap<>();
        collectFactors().forEach((key, value) -> hashes.put(key, sha256Hex(value).substring(0, 16)));
        return hashes;
    }

    // ------------------------------------------------------------------ 内部实现

    private String buildMachineCode(Map<String, String> hashes) {
        List<String> values = new ArrayList<>(hashes.values());
        if (values.isEmpty()) {
            return "";
        }
        Collections.sort(values);
        String combined = String.join("|", values);
        String hex = sha256Hex(combined).substring(0, 20).toUpperCase(Locale.ROOT);
        StringBuilder sb = new StringBuilder(hex.length() + hex.length() / 4);
        for (int i = 0; i < hex.length(); i++) {
            if (i > 0 && i % 4 == 0) {
                sb.append('-');
            }
            sb.append(hex.charAt(i));
        }
        return sb.toString();
    }

    private void putIfValid(Map<String, String> map, String key, String value) {
        if (value == null) {
            return;
        }
        String v = value.trim();
        if (v.isEmpty() || INVALID_VALUES.contains(v.toLowerCase(Locale.ROOT))) {
            return;
        }
        map.put(key, v);
    }

    private String primaryMac() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces != null && interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) {
                    continue;
                }
                String name = ni.getName() == null ? "" : ni.getName().toLowerCase(Locale.ROOT);
                String display = ni.getDisplayName() == null ? "" : ni.getDisplayName().toLowerCase(Locale.ROOT);
                if (name.contains("vmware") || name.contains("vbox") || name.contains("virtual")
                        || display.contains("vmware") || display.contains("virtual")
                        || display.contains("hyper-v") || display.contains("bluetooth")) {
                    continue;
                }
                byte[] mac = ni.getHardwareAddress();
                if (mac == null || mac.length < 6) {
                    continue;
                }
                StringBuilder sb = new StringBuilder();
                for (byte b : mac) {
                    sb.append(String.format("%02X", b));
                }
                return sb.toString();
            }
        } catch (Exception e) {
            log.warn("采集 MAC 失败：{}", e.getMessage());
        }
        return "";
    }

    private String matchQuoted(String text, String key) {
        if (text == null) {
            return "";
        }
        Matcher matcher = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*=\\s*\"([^\"]+)\"").matcher(text);
        return matcher.find() ? matcher.group(1) : "";
    }

    private String parseColonValue(String text, String key) {
        if (text == null) {
            return "";
        }
        for (String line : text.split("\\r?\\n")) {
            String trimmed = line.trim();
            if (trimmed.startsWith(key)) {
                int idx = trimmed.indexOf(':');
                if (idx >= 0) {
                    return trimmed.substring(idx + 1).trim();
                }
            }
        }
        return "";
    }

    private String parseRegValue(String output) {
        if (output == null) {
            return "";
        }
        for (String line : output.split("\\r?\\n")) {
            String trimmed = line.trim();
            if (trimmed.startsWith("MachineGuid")) {
                String[] parts = trimmed.split("\\s+");
                return parts.length >= 3 ? parts[parts.length - 1] : "";
            }
        }
        return "";
    }

    private String execPs(String command) {
        return exec("powershell", "-NoProfile", "-NonInteractive", "-Command", command);
    }

    private String exec(String... command) {
        Process process = null;
        try {
            process = new ProcessBuilder(command).redirectErrorStream(true).start();
            if (!process.waitFor(5, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                log.warn("命令超时：{}", String.join(" ", command));
                return "";
            }
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), Charset.defaultCharset()))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append('\n');
                }
                return sb.toString();
            }
        } catch (Exception e) {
            log.warn("命令执行失败：{} -> {}", String.join(" ", command), e.getMessage());
            return "";
        } finally {
            if (process != null && process.isAlive()) {
                process.destroyForcibly();
            }
        }
    }

    private String sha256Hex(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 不可用", e);
        }
    }
}
