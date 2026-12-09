package com.project.Insurance.Services;

import com.project.Insurance.Entity.ActivityHistory;
import com.project.Insurance.Entity.AuditLog;
import com.project.Insurance.Entity.User;
import com.project.Insurance.Repository.ActivityHistoryRepository;
import com.project.Insurance.Repository.AuditLogRepository;

import org.springframework.stereotype.Service;

@Service
public class AuditActivityService {

    private final AuditLogRepository auditLogRepository;
    private final ActivityHistoryRepository activityRepository;

    public AuditActivityService(
            AuditLogRepository auditLogRepository,
            ActivityHistoryRepository activityRepository) {

        this.auditLogRepository = auditLogRepository;
        this.activityRepository = activityRepository;
    }

    public void record(
            User user,
            String action,
            String entityType,
            Long entityId,
            String description) {

        AuditLog audit = new AuditLog();

        audit.setUser(user);
        audit.setAction(action);
        audit.setEntityType(entityType);
        audit.setEntityId(entityId);

        auditLogRepository.save(audit);

        ActivityHistory activity = new ActivityHistory();

        activity.setUser(user);
        activity.setActivityType(action);
        activity.setDescription(description);
        activity.setReferenceType(entityType);
        activity.setReferenceId(entityId);

        activityRepository.save(activity);
    }
}