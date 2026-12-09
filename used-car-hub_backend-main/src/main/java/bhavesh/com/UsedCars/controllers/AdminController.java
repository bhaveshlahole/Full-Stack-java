package bhavesh.com.UsedCars.controllers;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import bhavesh.com.UsedCars.Entity.AccountStatus;
import bhavesh.com.UsedCars.Entity.Car;
import bhavesh.com.UsedCars.Entity.Enquiry;
import bhavesh.com.UsedCars.Entity.Purchase;
import bhavesh.com.UsedCars.Entity.TestDrive;
import bhavesh.com.UsedCars.Entity.User;
import bhavesh.com.UsedCars.Repository.PurchaseRepository;
import bhavesh.com.UsedCars.Services.CarServices;
import bhavesh.com.UsedCars.Services.EnquiryServices;
import bhavesh.com.UsedCars.Services.NotificationServices;
import bhavesh.com.UsedCars.Services.SavedSearchServices;
import bhavesh.com.UsedCars.Services.TestDriveServices;
import bhavesh.com.UsedCars.Services.UserServices;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

	@Autowired
	private CarServices carServices;

	@Autowired
	private UserServices userServices;

	@Autowired
	private EnquiryServices enquiryServices;

	@Autowired
	private TestDriveServices testDriveServices;

	@Autowired
	private PurchaseRepository purchaseRepository;

	@Autowired
	private NotificationServices notificationServices;

	@Autowired
	private SavedSearchServices savedSearchServices;

	@GetMapping("/stats")
	public Map<String, Object> stats() {
		List<Car> allCars = carServices.getAllCars();
		List<User> allUsers = userServices.getAllUsers();
		List<Purchase> purchases = purchaseRepository.findAll();

		long active = allCars.stream().filter(c -> "APPROVED".equals(c.getListingStatus())).count();
		long pending = allCars.stream().filter(c -> "PENDING".equals(c.getListingStatus())).count();
		long sold = allCars.stream().filter(c -> "SOLD".equals(c.getListingStatus())).count();
		long sellers = allUsers.stream().filter(u -> u.getRole().name().equals("SELLER")).count();
		long customers = allUsers.stream().filter(u -> u.getRole().name().equals("CUSTOMER")).count();
		double revenue = purchases.stream()
				.mapToDouble(p -> parsePrice(p.getPrice())).sum();

		Map<String, Object> stats = new LinkedHashMap<>();
		stats.put("totalUsers", allUsers.size());
		stats.put("totalSellers", sellers);
		stats.put("totalCustomers", customers);
		stats.put("totalCars", allCars.size());
		stats.put("activeListings", active);
		stats.put("pendingListings", pending);
		stats.put("soldCars", sold);
		stats.put("totalEnquiries", enquiryServices.getAllEnquiry().size());
		stats.put("totalTestDrives", testDriveServices.getAll().size());
		stats.put("totalPurchases", purchases.size());
		stats.put("revenue", revenue);
		stats.put("popularBrands", carServices.getPopularBrands(8));
		return stats;
	}

	@GetMapping("/cars")
	public List<Car> adminCars(@RequestParam(defaultValue = "ALL") String status) {
		if ("ALL".equalsIgnoreCase(status)) {
			return carServices.getAllCars();
		}
		return carServices.getByStatus(status);
	}

	@PatchMapping("/cars/{id}/approve")
	public ResponseEntity<?> approveCar(@PathVariable int id) {
		Car car = carServices.getCarById(id);
		if (car == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("message", "Car not found"));
		}
		car.setListingStatus("APPROVED");
		car.setApprovedAt(LocalDate.now());
		Car saved = carServices.updateCar(car);
		if (car.getSeller() != null) {
			notificationServices.send(car.getSeller().getUserId(),
					"Your listing " + car.getBrand() + " " + car.getModel()
							+ " has been approved and is now live.",
					"LISTING_APPROVED");
		}
		savedSearchServices.notifyMatchesFor(car);
		return ResponseEntity.ok(saved);
	}

	@PatchMapping("/cars/{id}/reject")
	public ResponseEntity<?> rejectCar(@PathVariable int id) {
		Car car = carServices.getCarById(id);
		if (car == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("message", "Car not found"));
		}
		car.setListingStatus("REJECTED");
		Car saved = carServices.updateCar(car);
		if (car.getSeller() != null) {
			notificationServices.send(car.getSeller().getUserId(),
					"Your listing " + car.getBrand() + " " + car.getModel()
							+ " was rejected. Please check the details and resubmit.",
					"LISTING_REJECTED");
		}
		return ResponseEntity.ok(saved);
	}

	@PatchMapping("/cars/{id}/feature")
	public ResponseEntity<?> toggleFeature(@PathVariable int id,
			@RequestBody Map<String, Object> body) {
		Car car = carServices.getCarById(id);
		if (car == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("message", "Car not found"));
		}
		car.setFeatured(Boolean.TRUE.equals(body.get("featured")));
		return ResponseEntity.ok(carServices.updateCar(car));
	}

	@DeleteMapping("/cars/{id}")
	public ResponseEntity<?> deleteCar(@PathVariable int id) {
		carServices.deleteCar(id);
		return ResponseEntity.ok(Map.of("message", "Car deleted"));
	}

	@GetMapping("/users")
	public List<User> users() {
		return userServices.getAllUsers();
	}

	@PatchMapping("/users/{id}/status")
	public ResponseEntity<?> setUserStatus(@PathVariable int id,
			@RequestBody Map<String, String> body) {
		AccountStatus status;
		try {
			status = AccountStatus.valueOf(body.get("status"));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("message", "Invalid status"));
		}
		User user = userServices.setStatus(id, status);
		if (user == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("message", "User not found"));
		}
		return ResponseEntity.ok(user);
	}

	@GetMapping("/enquiries")
	public List<Enquiry> enquiries() {
		return enquiryServices.getAllEnquiry();
	}

	@GetMapping("/testdrives")
	public List<TestDrive> testdrives() {
		return testDriveServices.getAll();
	}

	@PatchMapping("/testdrives/{id}/status")
	public ResponseEntity<?> updateTestDriveStatus(@PathVariable int id,
			@RequestBody Map<String, String> body) {
		TestDrive testDrive = testDriveServices.updateStatus(id, body.get("status"));
		if (testDrive == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("message", "Test drive not found"));
		}
		return ResponseEntity.ok(testDrive);
	}

	@GetMapping("/purchases")
	public List<Purchase> purchases() {
		return purchaseRepository.findAll();
	}

	private double parsePrice(String price) {
		if (price == null) {
			return 0;
		}
		try {
			return Double.parseDouble(price.replaceAll("[^0-9.]", ""));
		} catch (NumberFormatException e) {
			return 0;
		}
	}
}