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
import org.springframework.web.bind.annotation.RestController;

import bhavesh.com.UsedCars.Entity.SellerReview;
import bhavesh.com.UsedCars.Entity.User;
import bhavesh.com.UsedCars.security.AuthUtil;
import bhavesh.com.UsedCars.Services.ReviewServices;
import bhavesh.com.UsedCars.Services.UserServices;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

	@Autowired
	private ReviewServices reviewServices;

	@Autowired
	private UserServices userServices;

	@GetMapping("/seller/{sellerId}")
	public List<Map<String, Object>> forSeller(@PathVariable int sellerId) {
		return reviewServices.forSeller(sellerId);
	}

	@GetMapping("/seller/{sellerId}/summary")
	public Map<String, Object> summary(@PathVariable int sellerId) {
		return reviewServices.summary(sellerId);
	}

	@PostMapping
	public ResponseEntity<?> addReview(@RequestBody Map<String, Object> body) {
		Integer sellerId = body.get("sellerId") == null ? null
				: Integer.valueOf(body.get("sellerId").toString());
		int rating = body.get("rating") == null ? 0
				: Integer.parseInt(body.get("rating").toString());
		String comment = body.get("comment") == null ? "" : body.get("comment").toString();
		if (sellerId == null || rating < 1 || rating > 5 || comment.isBlank()) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("message", "sellerId, rating (1-5) and comment are required"));
		}
		if (sellerId == AuthUtil.currentUserId()) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("message", "You cannot review yourself"));
		}
		User seller = userServices.getById(sellerId);
		if (seller == null || !seller.getRole().name().equals("SELLER")) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("message", "Seller not found"));
		}
		SellerReview review = reviewServices.add(AuthUtil.currentUserId(), sellerId,
				rating, comment);
		return ResponseEntity.ok(review);
	}
}