package bhavesh.com.UsedCars.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import bhavesh.com.UsedCars.Entity.Announcement;
import bhavesh.com.UsedCars.Services.AnnouncementServices;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

	@Autowired
	private AnnouncementServices announcementServices;

	@GetMapping
	public List<Announcement> announcements() {
		return announcementServices.all();
	}
}