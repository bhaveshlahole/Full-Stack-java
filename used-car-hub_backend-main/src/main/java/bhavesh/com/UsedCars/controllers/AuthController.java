package bhavesh.com.UsedCars.controllers;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import bhavesh.com.UsedCars.Entity.Role;
import bhavesh.com.UsedCars.Entity.User;
import bhavesh.com.UsedCars.Repository.UserRepository;
import bhavesh.com.UsedCars.security.AuthUtil;
import bhavesh.com.UsedCars.security.JwtUtil;
import bhavesh.com.UsedCars.Services.FileStorageService;
import bhavesh.com.UsedCars.Services.UserServices;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	@Autowired
	private UserServices userServices;

	@Autowired
	private JwtUtil jwtUtil;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private FileStorageService fileStorageService;

	@PostMapping("/register")
	public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
		String roleStr = body.getOrDefault("role", "CUSTOMER").toUpperCase();
		Role role;
		try {
			role = Role.valueOf(roleStr);
		} catch (IllegalArgumentException e) {
			role = Role.CUSTOMER;
		}
		if (role == Role.ADMIN) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN)
					.body(Map.of("message", "Admin accounts cannot be registered"));
		}

		try {
			User user = userServices.register(
					body.get("name"), body.get("email"), body.get("phone"),
					body.get("password"), role);
			String token = jwtUtil.generateToken(user.getUserId(), user.getEmail(),
					user.getRole().name());
			return ResponseEntity.status(HttpStatus.CREATED)
					.body(Map.of("token", token, "user", user));
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("message", e.getMessage()));
		}
	}

	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
		User user = userServices.login(body.get("email"), body.get("password"))
				.orElse(null);
		if (user == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
					.body(Map.of("message", "Invalid email or password"));
		}
		String token = jwtUtil.generateToken(user.getUserId(), user.getEmail(),
				user.getRole().name());
		return ResponseEntity.ok(Map.of("token", token, "user", user));
	}

	@GetMapping("/me")
	public ResponseEntity<?> me() {
		User user = userServices.getById(AuthUtil.currentUserId());
		if (user == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
					.body(Map.of("message", "User not found"));
		}
		return ResponseEntity.ok(user);
	}

	@PutMapping("/profile")
	public ResponseEntity<?> updateProfile(@RequestBody Map<String, String> body) {
		User user = userServices.getById(AuthUtil.currentUserId());
		if (user == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
					.body(Map.of("message", "User not found"));
		}
		if (body.get("name") != null && !body.get("name").isBlank()) {
			user.setName(body.get("name"));
		}
		if (body.get("phone") != null && !body.get("phone").isBlank()) {
			user.setPhone(body.get("phone"));
		}
		if (body.get("profileImage") != null) {
			user.setProfileImage(body.get("profileImage"));
		}
		return ResponseEntity.ok(userServices.updateProfile(user));
	}

	@PutMapping("/password")
	public ResponseEntity<?> changePassword(@RequestBody Map<String, String> body) {
		boolean changed = userServices.changePassword(AuthUtil.currentUserId(),
				body.get("oldPassword"), body.get("newPassword"));
		if (!changed) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("message", "Current password is incorrect"));
		}
		return ResponseEntity.ok(Map.of("message", "Password updated"));
	}

	@PostMapping("/document")
	public ResponseEntity<?> uploadDocument(@RequestParam("document") MultipartFile document) {
		if (document.isEmpty() || document.getOriginalFilename() == null) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("message", "Document file is required"));
		}
		String name = document.getOriginalFilename().toLowerCase();
		String ext = "";
		int dot = name.lastIndexOf('.');
		if (dot >= 0) {
			ext = name.substring(dot);
		}
		if (!ext.matches("\\.(jpg|jpeg|png|pdf)$")) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("message", "Only jpg, jpeg, png or pdf files are allowed"));
		}
		String fileName = fileStorageService.storeFile(document);

		User user = userServices.getById(AuthUtil.currentUserId());
		if (user == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
					.body(Map.of("message", "User not found"));
		}
		user.setDocumentImage("/uploads/" + fileName);
		User saved = userServices.updateProfile(user);
		return ResponseEntity.ok(Map.of("message", "Document uploaded, pending verification",
				"user", saved));
	}
}