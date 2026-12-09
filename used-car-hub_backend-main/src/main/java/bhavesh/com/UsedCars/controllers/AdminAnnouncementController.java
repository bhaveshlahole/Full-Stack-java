package bhavesh.com.UsedCars.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import bhavesh.com.UsedCars.Entity.Announcement;
import bhavesh.com.UsedCars.Services.AnnouncementServices;

@RestController
@RequestMapping("/api/admin/announcements")
public class AdminAnnouncementController {

	@Autowired
	private AnnouncementServices announcementServices;

	@GetMapping
	public List<Announcement> all() {
		return announcementServices.all();
	}

	@PostMapping
	public ResponseEntity<?> publish(@RequestBody Map<String, String> body) {
		String title = body.get("title");
		String message = body.get("message");
		boolean notifyUsers = Boolean.parseBoolean(body.getOrDefault("notifyUsers", "true"));
		if (title == null || title.isBlank() || message == null || message.isBlank()) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("message", "title and message are required"));
		}
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(announcementServices.publish(title, message, notifyUsers));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> delete(@PathVariable int id) {
		announcementServices.delete(id);
		return ResponseEntity.ok(Map.of("message", "Announcement deleted"));
	}
}