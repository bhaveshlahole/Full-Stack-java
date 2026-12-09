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

import bhavesh.com.UsedCars.Entity.SavedSearch;
import bhavesh.com.UsedCars.security.AuthUtil;
import bhavesh.com.UsedCars.Services.SavedSearchServices;

@RestController
@RequestMapping("/api/saved-searches")
public class SavedSearchController {

	@Autowired
	private SavedSearchServices searchServices;

	@GetMapping
	public List<SavedSearch> mySearches() {
		return searchServices.forUser(AuthUtil.currentUserId());
	}

	@PostMapping
	public ResponseEntity<?> save(@RequestBody Map<String, Object> body) {
		String keyword = body.get("keyword") == null ? null : body.get("keyword").toString();
		String brand = body.get("brand") == null ? null : body.get("brand").toString();
		String fuelType = body.get("fuelType") == null ? null : body.get("fuelType").toString();
		Double minPrice = body.get("minPrice") == null ? null
				: Double.parseDouble(body.get("minPrice").toString());
		Double maxPrice = body.get("maxPrice") == null ? null
				: Double.parseDouble(body.get("maxPrice").toString());
		if ((keyword == null || keyword.isBlank()) && (brand == null || brand.isBlank())
				&& minPrice == null && maxPrice == null) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("message", "Provide at least one search criteria"));
		}
		SavedSearch search = searchServices.save(AuthUtil.currentUserId(), keyword,
				brand, fuelType, minPrice, maxPrice);
		return ResponseEntity.status(HttpStatus.CREATED).body(search);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> delete(@PathVariable int id) {
		searchServices.delete(id);
		return ResponseEntity.ok(Map.of("message", "Saved search deleted"));
	}
}