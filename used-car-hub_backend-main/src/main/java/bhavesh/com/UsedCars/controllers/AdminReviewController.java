package bhavesh.com.UsedCars.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import bhavesh.com.UsedCars.Services.ReviewServices;

@RestController
@RequestMapping("/api/admin/reviews")
public class AdminReviewController {

	@Autowired
	private ReviewServices reviewServices;

	@GetMapping
	public List<Map<String, Object>> all() {
		return reviewServices.all();
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> delete(@PathVariable int id) {
		reviewServices.delete(id);
		return ResponseEntity.ok(Map.of("message", "Review deleted"));
	}
}