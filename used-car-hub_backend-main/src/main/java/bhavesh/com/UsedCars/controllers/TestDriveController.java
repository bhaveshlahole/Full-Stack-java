package bhavesh.com.UsedCars.controllers;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import bhavesh.com.UsedCars.Entity.Car;
import bhavesh.com.UsedCars.Entity.TestDrive;
import bhavesh.com.UsedCars.Entity.User;
import bhavesh.com.UsedCars.security.AuthUtil;
import bhavesh.com.UsedCars.Services.CarServices;
import bhavesh.com.UsedCars.Services.NotificationServices;
import bhavesh.com.UsedCars.Services.TestDriveServices;
import bhavesh.com.UsedCars.Services.UserServices;

@RestController
@RequestMapping("/api/testdrives")
public class TestDriveController {

	@Autowired
	private TestDriveServices testDriveServices;

	@Autowired
	private CarServices carServices;

	@Autowired
	private UserServices userServices;

	@Autowired
	private NotificationServices notificationServices;

	@GetMapping("/mine")
	public List<TestDrive> myTestDrives() {
		return testDriveServices.forSeller(AuthUtil.currentUserId());
	}

	@PostMapping
	public ResponseEntity<?> bookTestDrive(@RequestBody TestDrive testDrive) {
		Car car = carServices.getCarById(testDrive.getCarId());
		if (car == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("message", "Car not found"));
		}
		User user = userServices.getById(AuthUtil.currentUserId());
		testDrive.setUserId(user.getUserId());
		testDrive.setCustomerName(user.getName());
		testDrive.setMobile(user.getPhone());
		testDrive.setCreatedAt(LocalDate.now());
		TestDrive saved = testDriveServices.bookTestDrive(testDrive);

		if (car.getSeller() != null) {
			notificationServices.send(car.getSeller().getUserId(),
					"New test-drive request for your " + car.getBrand() + " "
							+ car.getModel() + " on " + testDrive.getPreferredDate(),
					"TEST_DRIVE");
		}
		return ResponseEntity.status(HttpStatus.CREATED).body(saved);
	}
}