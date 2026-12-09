package com.project.Insurance.Services;

import com.project.Insurance.Entity.SystemSetting;
import com.project.Insurance.Repository.SystemSettingRepository;
import com.project.Insurance.Security.AccessService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SystemSettingService {

    private final SystemSettingRepository repository;
    private final AccessService accessService;

    public SystemSettingService(
            SystemSettingRepository repository,
            AccessService accessService) {

        this.repository = repository;
        this.accessService = accessService;
    }

    public List<SystemSetting> getAll() {
        return repository.findAll();
    }

    public SystemSetting getByKey(String key) {
        return repository.findBySettingKey(key)
                .orElseThrow(() ->
                        new RuntimeException("Setting not found: " + key));
    }

    public SystemSetting upsert(String key, String value, String description) {
        SystemSetting setting = repository.findBySettingKey(key)
                .orElseGet(() -> {
                    SystemSetting s = new SystemSetting();
                    s.setSettingKey(key);
                    return s;
                });

        setting.setSettingValue(value);

        if (description != null) {
            setting.setDescription(description);
        }

        setting.setUpdatedAt(LocalDateTime.now());
        setting.setUpdatedBy(accessService.getCurrentUser());

        return repository.save(setting);
    }
}