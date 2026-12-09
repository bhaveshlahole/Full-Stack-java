package com.project.Insurance.Services;

import com.project.Insurance.Entity.ActivityLog;
import com.project.Insurance.Entity.User;
import com.project.Insurance.Repository.ActivityLogRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ActivityLogService {

    private final ActivityLogRepository repository;

    public ActivityLogService(ActivityLogRepository repository) {
        this.repository = repository;
    }

    public void log(User user, String action, String description) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setAction(action);
        log.setDescription(description);
        repository.save(log);
    }

    public List<ActivityLog> getAll() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    public List<ActivityLog> getByUser(Long userId) {
        return repository.findByUserIdOrderByCreatedAtDesc(userId);
    }
}
