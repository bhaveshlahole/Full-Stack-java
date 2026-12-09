package com.project.Insurance.Repository;

import com.project.Insurance.Entity.ActivityHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ActivityHistoryRepository
        extends JpaRepository<ActivityHistory, Long> {

    List<ActivityHistory> findByUserIdOrderByCreatedAtDesc(Long userId);
}