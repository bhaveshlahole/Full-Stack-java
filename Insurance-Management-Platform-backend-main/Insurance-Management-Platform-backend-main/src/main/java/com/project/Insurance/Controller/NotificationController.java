package com.project.Insurance.Controller;
import com.project.Insurance.Entity.Notification;
import com.project.Insurance.Entity.User;
import com.project.Insurance.Repository.UserRepository;
import com.project.Insurance.Services.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin("*")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserRepository userRepository;

    public NotificationController(NotificationService notificationService, UserRepository userRepository) {
        this.notificationService = notificationService;
        this.userRepository = userRepository;
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Notification>> getByUser(
            @PathVariable Long userId) {
        return ResponseEntity.ok(notificationService.getByUserId(userId));
    }

    @PostMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<Notification> create(
            @PathVariable Long userId,
            @RequestBody Map<String, String> body) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(notificationService.create(
                user,
                body.getOrDefault("title", "Reminder"),
                body.getOrDefault("message", "You have a new reminder")));
    }

    @PostMapping("/broadcast")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> broadcast(@RequestBody Map<String, String> body) {
        String title = body.getOrDefault("title", "Notification");
        String message = body.getOrDefault("message", "");
        String role = body.getOrDefault("role", "ALL").toUpperCase();
        int count;
        switch (role) {
            case "AGENT" -> count = notificationService.sendToRole(com.project.Insurance.Enum.Role.AGENT, title, message);
            case "CUSTOMER" -> count = notificationService.sendToRole(com.project.Insurance.Enum.Role.CUSTOMER, title, message);
            case "ADMIN" -> count = notificationService.sendToRole(com.project.Insurance.Enum.Role.ADMIN, title, message);
            default -> count = notificationService.sendToAll(title, message);
        }
        return ResponseEntity.ok(Map.of(
                "sent", count,
                "message", "Notification sent to " + count + " user(s)"));
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<Notification> markAsRead(@PathVariable Long id) {
        return ResponseEntity.ok(notificationService.markAsRead(id));
    }

    @PutMapping("/user/{userId}/read-all")
    public ResponseEntity<String> markAllAsRead(@PathVariable Long userId) {
        notificationService.markAllAsRead(userId);
        return ResponseEntity.ok("All notifications marked as read");
    }
}