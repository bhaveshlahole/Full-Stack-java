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
import bhavesh.com.UsedCars.Entity.Purchase;
import bhavesh.com.UsedCars.Services.CarServices;
import bhavesh.com.UsedCars.Services.NotificationServices;
import bhavesh.com.UsedCars.Services.PurchaseServices;
import bhavesh.com.UsedCars.security.AuthUtil;

@RestController
@RequestMapping("/api/purchases")
public class PurchaseController {

	@Autowired
	private PurchaseServices purchaseServices;

	@Autowired
	private CarServices carServices;

	@Autowired
	private NotificationServices notificationServices;

	@PostMapping
	public ResponseEntity<?> buyCar(@RequestBody Purchase purchase) {
		Car car = carServices.getCarById(purchase.getCarId());
		if (car == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("message", "Car not found"));
		}
		if (!"APPROVED".equals(car.getListingStatus())) {
			return ResponseEntity.status(HttpStatus.CONFLICT)
					.body(Map.of("message", "This car is no longer available"));
		}

		purchase.setCarName(car.getBrand() + " " + car.getModel());
		purchase.setPrice(car.getPrice());
		purchase.setPurchaseDate(LocalDate.now());

		purchaseServices.addPurchase(purchase);

		car.setListingStatus("SOLD");
		carServices.updateCar(car);

		if (car.getSeller() != null) {
			notificationServices.send(car.getSeller().getUserId(),
					"Your car " + car.getBrand() + " " + car.getModel()
							+ " has been purchased by " + purchase.getCustomerName(),
					"SOLD");
		}

		return ResponseEntity.status(HttpStatus.CREATED).body(purchase);
	}

	@GetMapping
	public List<Purchase> getPurchases() {
		return purchaseServices.getAllPurchases();
	}

	@GetMapping("/mine")
	public List<Purchase> myPurchases() {
		return purchaseServices.forSeller(AuthUtil.currentUserId());
	}
}