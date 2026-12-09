package bhavesh.com.UsedCars.Services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import bhavesh.com.UsedCars.Entity.Notification;
import bhavesh.com.UsedCars.Repository.NotificationRepository;

@Service
public class NotificationServices {

	@Autowired
	private NotificationRepository notificationRepo;

	public void send(int userId, String message, String type) {
		Notification notification = new Notification();
		notification.setUserId(userId);
		notification.setMessage(message);
		notification.setType(type);
		notificationRepo.save(notification);
	}

	public List<Notification> getForUser(int userId) {
		return notificationRepo.findByUserIdOrderByCreatedAtDesc(userId);
	}

	public long unreadCount(int userId) {
		return notificationRepo.countByUserIdAndReadFalse(userId);
	}

	public void markAllRead(int userId) {
		for (Notification notification : notificationRepo.findByUserIdOrderByCreatedAtDesc(userId)) {
			if (!notification.isRead()) {
				notification.setRead(true);
				notificationRepo.save(notification);
			}
		}
	}
}