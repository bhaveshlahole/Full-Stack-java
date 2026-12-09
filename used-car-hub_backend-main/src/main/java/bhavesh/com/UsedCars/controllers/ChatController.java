package bhavesh.com.UsedCars.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import bhavesh.com.UsedCars.Entity.ChatMessage;
import bhavesh.com.UsedCars.security.AuthUtil;
import bhavesh.com.UsedCars.Services.ChatServices;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

	@Autowired
	private ChatServices chatServices;

	@GetMapping("/threads")
	public List<Map<String, Object>> threads() {
		return chatServices.threads(AuthUtil.currentUserId());
	}

	@GetMapping("/{otherUserId}")
	public List<ChatMessage> conversation(@PathVariable int otherUserId,
			@RequestParam(required = false) Integer carId) {
		return chatServices.conversation(AuthUtil.currentUserId(), otherUserId, carId);
	}

	@PostMapping
	public ResponseEntity<?> send(@RequestBody Map<String, Object> body) {
		String message = body.get("message") == null ? "" : body.get("message").toString();
		if (message.isBlank()) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("message", "Message cannot be empty"));
		}
		Integer receiverId = body.get("receiverId") == null ? null
				: Integer.valueOf(body.get("receiverId").toString());
		if (receiverId == null || receiverId == AuthUtil.currentUserId()) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("message", "Invalid receiver"));
		}
		Integer carId = body.get("carId") == null ? null
				: Integer.valueOf(body.get("carId").toString());
		return ResponseEntity.ok(chatServices.send(AuthUtil.currentUserId(), receiverId,
				carId, message));
	}

	@PostMapping("/read")
	public ResponseEntity<?> markRead(@RequestBody Map<String, Object> body) {
		Integer otherUserId = body.get("otherUserId") == null ? null
				: Integer.valueOf(body.get("otherUserId").toString());
		Integer carId = body.get("carId") == null ? null
				: Integer.valueOf(body.get("carId").toString());
		if (otherUserId == null) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("message", "otherUserId required"));
		}
		chatServices.markRead(AuthUtil.currentUserId(), otherUserId, carId);
		return ResponseEntity.ok(Map.of("message", "marked read"));
	}

	@GetMapping("/unread-count")
	public Map<String, Object> unreadCount() {
		return Map.of("count", chatServices.unreadCount(AuthUtil.currentUserId()));
	}
}