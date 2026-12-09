package com.project.Insurance.Controller;

import com.project.Insurance.Entity.SystemSetting;
import com.project.Insurance.Services.SystemSettingService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/settings")
@CrossOrigin("*")
@PreAuthorize("hasRole('ADMIN')")
public class SystemSettingController {

    private final SystemSettingService settingService;

    public SystemSettingController(SystemSettingService settingService) {
        this.settingService = settingService;
    }

    @GetMapping
    public ResponseEntity<List<SystemSetting>> getAll() {
        return ResponseEntity.ok(settingService.getAll());
    }

    @GetMapping("/{key}")
    public ResponseEntity<SystemSetting> getByKey(@PathVariable String key) {
        return ResponseEntity.ok(settingService.getByKey(key));
    }

    @PutMapping("/{key}")
    public ResponseEntity<SystemSetting> update(
            @PathVariable String key,
            @RequestParam String value,
            @RequestParam(required = false) String description) {

        return ResponseEntity.ok(
                settingService.upsert(key, value, description)
        );
    }
}