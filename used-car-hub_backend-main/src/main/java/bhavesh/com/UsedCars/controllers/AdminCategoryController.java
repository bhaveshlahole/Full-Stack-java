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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import bhavesh.com.UsedCars.Entity.CarBrand;
import bhavesh.com.UsedCars.Entity.CarLocation;
import bhavesh.com.UsedCars.Services.CategoryServices;

@RestController
@RequestMapping("/api/admin/categories")
public class AdminCategoryController {

	@Autowired
	private CategoryServices categoryServices;

	@GetMapping("/brands")
	public List<CarBrand> brands() {
		return categoryServices.brands();
	}

	@PostMapping("/brands")
	public ResponseEntity<?> addBrand(@RequestBody Map<String, String> body) {
		String name = body.get("name");
		if (name == null || name.isBlank()) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("message", "name is required"));
		}
		try {
			return ResponseEntity.status(HttpStatus.CREATED)
					.body(categoryServices.addBrand(name.trim()));
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("message", e.getMessage()));
		}
	}

	@PutMapping("/brands/{id}")
	public ResponseEntity<?> updateBrand(@PathVariable int id, @RequestBody Map<String, String> body) {
		CarBrand brand = categoryServices.updateBrand(id, body.get("name"));
		if (brand == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("message", "Brand not found"));
		}
		return ResponseEntity.ok(brand);
	}

	@DeleteMapping("/brands/{id}")
	public ResponseEntity<?> deleteBrand(@PathVariable int id) {
		categoryServices.deleteBrand(id);
		return ResponseEntity.ok(Map.of("message", "Brand deleted"));
	}

	@GetMapping("/locations")
	public List<CarLocation> locations() {
		return categoryServices.locations();
	}

	@PostMapping("/locations")
	public ResponseEntity<?> addLocation(@RequestBody Map<String, String> body) {
		String name = body.get("name");
		if (name == null || name.isBlank()) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("message", "name is required"));
		}
		try {
			return ResponseEntity.status(HttpStatus.CREATED)
					.body(categoryServices.addLocation(name.trim()));
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("message", e.getMessage()));
		}
	}

	@PutMapping("/locations/{id}")
	public ResponseEntity<?> updateLocation(@PathVariable int id, @RequestBody Map<String, String> body) {
		CarLocation location = categoryServices.updateLocation(id, body.get("name"));
		if (location == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("message", "Location not found"));
		}
		return ResponseEntity.ok(location);
	}

	@DeleteMapping("/locations/{id}")
	public ResponseEntity<?> deleteLocation(@PathVariable int id) {
		categoryServices.deleteLocation(id);
		return ResponseEntity.ok(Map.of("message", "Location deleted"));
	}
}