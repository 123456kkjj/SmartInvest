package com.grgbanking.wangdao.base.license;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 本地授权文件存取（激活记录、试用记录）。
 */
public class LicenseStore {

    private final Path dir;
    private final ObjectMapper mapper;

    public LicenseStore(String dataDir, ObjectMapper mapper) {
        this.dir = Paths.get(dataDir);
        this.mapper = mapper;
    }

    public synchronized ActivationRecord readActivation() {
        return read("license.json", ActivationRecord.class);
    }

    public synchronized void saveActivation(ActivationRecord record) {
        write("license.json", record);
    }

    public synchronized TrialRecord readOrCreateTrial() {
        TrialRecord record = read("trial.json", TrialRecord.class);
        if (record == null) {
            record = new TrialRecord();
            record.setFirstStartAt(System.currentTimeMillis() / 1000);
            write("trial.json", record);
        }
        return record;
    }

    private <T> T read(String name, Class<T> type) {
        Path file = dir.resolve(name);
        if (!Files.exists(file)) {
            return null;
        }
        try {
            return mapper.readValue(Files.readAllBytes(file), type);
        } catch (Exception e) {
            return null;
        }
    }

    private void write(String name, Object value) {
        try {
            Files.createDirectories(dir);
            Files.write(dir.resolve(name), mapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(value));
        } catch (IOException e) {
            throw new LicenseException("授权文件写入失败: " + e.getMessage());
        }
    }
}
