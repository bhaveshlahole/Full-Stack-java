package com.project.Insurance.Services;

import com.project.Insurance.Entity.AuditLog;
import com.project.Insurance.Repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AuditLogService {

    private final AuditLogRepository repository;

    public AuditLogService(AuditLogRepository repository) {
        this.repository = repository;
    }

    public List<AuditLog> getAll() {
        return repository.findAll();
    }

    public List<AuditLog> getByUserId(Long userId) {
        return repository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public AuditLog save(AuditLog auditLog) {
        return repository.save(auditLog);
    }
}