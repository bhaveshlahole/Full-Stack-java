package com.project.Insurance.Controller;
import org.springframework.security.access.prepost.PreAuthorize;
import com.project.Insurance.Entity.AuditLog;
import com.project.Insurance.Services.AuditLogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit-logs")
@CrossOrigin("*")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping
    public ResponseEntity<List<AuditLog>> getAll() {
        return ResponseEntity.ok(auditLogService.getAll());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<AuditLog>> getByUser(
            @PathVariable Long userId) {
        return ResponseEntity.ok(auditLogService.getByUserId(userId));
    }
}