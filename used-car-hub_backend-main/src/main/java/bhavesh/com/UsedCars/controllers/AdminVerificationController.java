package bhavesh.com.UsedCars.controllers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import bhavesh.com.UsedCars.Entity.User;
import bhavesh.com.UsedCars.Services.NotificationServices;
import bhavesh.com.UsedCars.Services.UserServices;

@RestController
@RequestMapping("/api/admin/verifications")
public class AdminVerificationController {

	@Autowired
	private UserServices userServices;

	@Autowired
	private NotificationServices notificationServices;

	@GetMapping
	public List<User> pendingVerifications() {
		List<User> result = new ArrayList<>();
		for (User user : userServices.getAllUsers()) {
			if (user.getRole().name().equals("SELLER") && !user.isVerified()) {
				result.add(user);
			}
		}
		return result;
	}

	@PatchMapping("/{id}/verify")
	public ResponseEntity<?> verify(@PathVariable int id) {
		User user = userServices.getById(id);
		if (user == null || !user.getRole().name().equals("SELLER")) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("message", "Seller not found"));
		}
		user.setVerified(true);
		User saved = userServices.updateProfile(user);
		notificationServices.send(saved.getUserId(),
				"Congratulations! Your seller account has been verified.",
				"SELLER_VERIFIED");
		return ResponseEntity.ok(saved);
	}
}