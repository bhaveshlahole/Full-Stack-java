package bhavesh.com.UsedCars.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import bhavesh.com.UsedCars.Entity.Car;
import bhavesh.com.UsedCars.Entity.CarImage;
import bhavesh.com.UsedCars.Entity.User;
import bhavesh.com.UsedCars.security.AuthUtil;
import bhavesh.com.UsedCars.Services.CarServices;
import bhavesh.com.UsedCars.Services.SavedSearchServices;
import bhavesh.com.UsedCars.Services.UserServices;

@RestController
@RequestMapping("/api/cars")
public class CarsController {

	@Autowired
	private CarServices carServices;

	@Autowired
	private UserServices userServices;

	@Autowired
	private SavedSearchServices savedSearchServices;

	@GetMapping
	public Page<Car> searchCars(
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false) String brand,
			@RequestParam(required = false) String model,
			@RequestParam(required = false) Double minPrice,
			@RequestParam(required = false) Double maxPrice,
			@RequestParam(required = false) Integer minYear,
			@RequestParam(required = false) Integer maxYear,
			@RequestParam(required = false) String location,
			@RequestParam(required = false) String fuelType,
			@RequestParam(required = false) String transmission,
			@RequestParam(required = false) Integer maxKm,
			@RequestParam(required = false) String sort,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "9") int size) {

		return carServices.searchCars(keyword, brand, model, minPrice, maxPrice,
				minYear, maxYear, location, fuelType, transmission, maxKm,
				sort, page, size);
	}

	@GetMapping("/brands")
	public List<String> getBrands() {
		return carServices.getDistinctBrands();
	}

	@GetMapping("/locations")
	public List<String> getLocations() {
		return carServices.getDistinctLocations();
	}

	@GetMapping("/featured")
	public List<Car> getFeatured() {
		return carServices.getFeaturedCars();
	}

	@GetMapping("/latest")
	public List<Car> getLatest() {
		return carServices.getLatestCars(8);
	}

	@GetMapping("/popular-brands")
	public List<Map<String, Object>> getPopularBrands() {
		return carServices.getPopularBrands(8);
	}

	@GetMapping("/mine")
	public List<Car> getMyCars() {
		return carServices.getBySeller(AuthUtil.currentUserId());
	}

	@GetMapping("/{id}")
	public ResponseEntity<?> getCarById(@PathVariable int id) {
		Car car = carServices.getCarById(id);
		if (car == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("message", "Car not found"));
		}
		carServices.incrementViews(id);
		List<CarImage> images = carServices.getImages(id);
		return ResponseEntity.ok(Map.of("car", car, "images", images));
	}

	@PostMapping
	public ResponseEntity<?> addCar(
			@RequestParam("brand") String brand,
			@RequestParam("model") String model,
			@RequestParam("mfgYear") int mfgYear,
			@RequestParam("kilometers") int kilometers,
			@RequestParam("fuleType") String fuleType,
			@RequestParam("price") String price,
			@RequestParam("colour") String colour,
			@RequestParam("ownerName") String ownerName,
			@RequestParam("mobile") String mobile,
			@RequestParam(value = "transmission", required = false) String transmission,
			@RequestParam(value = "condition", required = false) String condition,
			@RequestParam(value = "description", required = false) String description,
			@RequestParam(value = "location", required = false) String location,
			@RequestParam(value = "images", required = false) MultipartFile[] images) {

		User seller = userServices.getById(AuthUtil.currentUserId());
		Car car = new Car();
		car.setBrand(brand);
		car.setModel(model);
		car.setMfgYear(mfgYear);
		car.setKilometers(kilometers);
		car.setFuleType(fuleType);
		car.setPrice(price);
		car.setColour(colour);
		car.setOwnerName(ownerName);
		car.setMobile(mobile);
		car.setTransmission(transmission);
		car.setCondition(condition);
		car.setDescription(description);
		car.setLocation(location);

		Car saved = carServices.addNewCar(car, seller, images);
		return ResponseEntity.status(HttpStatus.CREATED).body(saved);
	}

	@PutMapping("/{id}")
	public ResponseEntity<?> updateCar(@PathVariable int id,
			@RequestParam("brand") String brand,
			@RequestParam("model") String model,
			@RequestParam("mfgYear") int mfgYear,
			@RequestParam("kilometers") int kilometers,
			@RequestParam("fuleType") String fuleType,
			@RequestParam("price") String price,
			@RequestParam("colour") String colour,
			@RequestParam("ownerName") String ownerName,
			@RequestParam("mobile") String mobile,
			@RequestParam(value = "transmission", required = false) String transmission,
			@RequestParam(value = "condition", required = false) String condition,
			@RequestParam(value = "description", required = false) String description,
			@RequestParam(value = "location", required = false) String location,
			@RequestParam(value = "images", required = false) MultipartFile[] images) {

		Car existing = carServices.getCarById(id);
		if (existing == null || !canManage(existing)) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("message", "Car not found"));
		}

		existing.setBrand(brand);
		existing.setModel(model);
		existing.setMfgYear(mfgYear);
		existing.setKilometers(kilometers);
		existing.setFuleType(fuleType);
		existing.setPrice(price);
		existing.setColour(colour);
		existing.setOwnerName(ownerName);
		existing.setMobile(mobile);
		existing.setTransmission(transmission);
		existing.setCondition(condition);
		existing.setDescription(description);
		existing.setLocation(location);

		if (images != null && images.length > 0) {
			carServices.replaceImages(existing, images);
		}

		return ResponseEntity.ok(carServices.updateCar(existing));
	}

	@PatchMapping("/{id}/pause")
	public ResponseEntity<?> pauseCar(@PathVariable int id) {
		Car car = carServices.getCarById(id);
		if (car == null || !canManage(car)) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("message", "Car not found"));
		}
		car.setListingStatus("PAUSED");
		return ResponseEntity.ok(carServices.updateCar(car));
	}

	@PatchMapping("/{id}/resume")
	public ResponseEntity<?> resumeCar(@PathVariable int id) {
		Car car = carServices.getCarById(id);
		if (car == null || !canManage(car)) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("message", "Car not found"));
		}
		car.setListingStatus("APPROVED");
		return ResponseEntity.ok(carServices.updateCar(car));
	}

	@PostMapping("/{id}/repost")
	public ResponseEntity<?> repostCar(@PathVariable int id) {
		Car car = carServices.getCarById(id);
		if (car == null || !canManage(car)) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("message", "Car not found"));
		}
		car.setListingStatus("APPROVED");
		car.setApprovedAt(java.time.LocalDate.now());
		Car saved = carServices.updateCar(car);
		savedSearchServices.notifyMatchesFor(saved);
		return ResponseEntity.ok(saved);
	}

	@PostMapping("/{id}/feature")
	public ResponseEntity<?> featureCar(@PathVariable int id) {
		Car car = carServices.getCarById(id);
		if (car == null || !canManage(car)) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("message", "Car not found"));
		}
		if (!"APPROVED".equals(car.getListingStatus())) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("message", "Only approved listings can be featured"));
		}
		car.setFeatured(true);
		return ResponseEntity.ok(carServices.updateCar(car));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> deleteCar(@PathVariable int id) {
		Car car = carServices.getCarById(id);
		if (car == null || !canManage(car)) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("message", "Car not found"));
		}
		carServices.deleteCar(id);
		return ResponseEntity.ok(Map.of("message", "Car deleted"));
	}

	private boolean canManage(Car car) {
		if (car.getSeller() == null) {
			return false;
		}
		User current = userServices.getById(AuthUtil.currentUserId());
		return current != null
				&& (current.getRole().name().equals("ADMIN")
						|| car.getSeller().getUserId() == current.getUserId());
	}
}