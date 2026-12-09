package bhavesh.com.UsedCars.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import bhavesh.com.UsedCars.Entity.Notification;
import bhavesh.com.UsedCars.security.AuthUtil;
import bhavesh.com.UsedCars.Services.NotificationServices;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

	@Autowired
	private NotificationServices notificationServices;

	@GetMapping
	public List<Notification> getNotifications() {
		return notificationServices.getForUser(AuthUtil.currentUserId());
	}

	@GetMapping("/unread-count")
	public Map<String, Long> unreadCount() {
		return Map.of("count", notificationServices.unreadCount(AuthUtil.currentUserId()));
	}

	@PatchMapping("/read-all")
	public ResponseEntity<?> markAllRead() {
		notificationServices.markAllRead(AuthUtil.currentUserId());
		return ResponseEntity.ok(Map.of("message", "All notifications marked as read"));
	}
}