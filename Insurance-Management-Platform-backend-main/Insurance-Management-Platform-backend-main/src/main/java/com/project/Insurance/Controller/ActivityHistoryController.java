package com.project.Insurance.Controller;
import com.project.Insurance.Entity.ActivityHistory;
import com.project.Insurance.Entity.User;
import com.project.Insurance.Enum.Role;
import com.project.Insurance.Security.AccessService;
import com.project.Insurance.Services.ActivityHistoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/activities")
@CrossOrigin("*")
public class ActivityHistoryController {

    private final ActivityHistoryService activityService;
    private final AccessService accessService;

    public ActivityHistoryController(ActivityHistoryService activityService, AccessService accessService) {
        this.activityService = activityService;
        this.accessService = accessService;
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ActivityHistory>> getByUser(
            @PathVariable Long userId) {
        User currentUser = accessService.getCurrentUser();
        if (currentUser.getRole() == Role.CUSTOMER && !currentUser.getId().equals(userId)) {
            throw new AccessDeniedException("You can only view your own activity");
        }
        return ResponseEntity.ok(activityService.getByUserId(userId));
    }
}