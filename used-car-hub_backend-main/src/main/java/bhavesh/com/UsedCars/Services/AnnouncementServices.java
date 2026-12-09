package bhavesh.com.UsedCars.Services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import bhavesh.com.UsedCars.Entity.Announcement;
import bhavesh.com.UsedCars.Entity.User;
import bhavesh.com.UsedCars.Repository.AnnouncementRepository;
import bhavesh.com.UsedCars.Repository.UserRepository;

@Service
public class AnnouncementServices {

	@Autowired
	private AnnouncementRepository announcementRepo;

	@Autowired
	private UserRepository userRepo;

	@Autowired
	private NotificationServices notificationServices;

	public Announcement publish(String title, String message, boolean notifyUsers) {
		Announcement announcement = new Announcement();
		announcement.setTitle(title);
		announcement.setMessage(message);
		announcement = announcementRepo.save(announcement);
		if (notifyUsers) {
			List<User> users = userRepo.findAll();
			for (User user : users) {
				notificationServices.send(user.getUserId(),
						"Announcement: " + title + " - " + message, "ANNOUNCEMENT");
			}
		}
		return announcement;
	}

	public List<Announcement> all() {
		return announcementRepo.findAllByOrderByCreatedAtDesc();
	}

	public void delete(int id) {
		announcementRepo.deleteById(id);
	}
}