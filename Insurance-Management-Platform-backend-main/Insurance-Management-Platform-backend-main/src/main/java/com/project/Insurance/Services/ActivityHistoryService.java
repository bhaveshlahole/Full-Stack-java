package com.project.Insurance.Services;

import com.project.Insurance.Entity.ActivityHistory;
import com.project.Insurance.Repository.ActivityHistoryRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ActivityHistoryService {

    private final ActivityHistoryRepository repository;

    public ActivityHistoryService(ActivityHistoryRepository repository) {
        this.repository = repository;
    }

    public List<ActivityHistory> getByUserId(Long userId) {
        return repository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public ActivityHistory save(ActivityHistory activity) {
        return repository.save(activity);
    }
}