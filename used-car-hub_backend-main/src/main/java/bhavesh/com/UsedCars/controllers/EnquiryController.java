package bhavesh.com.UsedCars.controllers;

import java.time.LocalDate;
import java.util.List;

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

import bhavesh.com.UsedCars.Entity.Car;
import bhavesh.com.UsedCars.Entity.Enquiry;
import bhavesh.com.UsedCars.Entity.User;
import bhavesh.com.UsedCars.Repository.EnquiryRepository;
import bhavesh.com.UsedCars.Repository.UserRepository;
import bhavesh.com.UsedCars.security.AuthUtil;
import bhavesh.com.UsedCars.Services.CarServices;
import bhavesh.com.UsedCars.Services.EnquiryServices;
import bhavesh.com.UsedCars.Services.NotificationServices;

@RestController
@RequestMapping("/api/enquiries")
public class EnquiryController {

	@Autowired
	private EnquiryServices enqServices;

	@Autowired
	private CarServices carServices;

	@Autowired
	private NotificationServices notificationServices;

	@Autowired
	private EnquiryRepository enquiryRepository;

	@Autowired
	private UserRepository userRepository;

	@PostMapping
	public ResponseEntity<?> saveEnquiry(@RequestBody Enquiry enquiry) {
		Car car = carServices.getCarById(enquiry.getCarId());
		if (car == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(java.util.Map.of("message", "Car not found"));
		}
		enquiry.setEnquiryDate(LocalDate.now());
		Enquiry saved = enqServices.addNewEnquiry(enquiry);

		if (car.getSeller() != null) {
			notificationServices.send(car.getSeller().getUserId(),
					"New enquiry from " + enquiry.getCustomerName() + " for your "
							+ car.getBrand() + " " + car.getModel(),
					"ENQUIRY");
		}
		return ResponseEntity.status(HttpStatus.CREATED).body(saved);
	}

	@GetMapping("/mine")
	public List<Enquiry> myEnquiries() {
		User user = userRepository.findById(AuthUtil.currentUserId()).orElse(null);
		if (user == null) {
			return List.of();
		}
		List<Integer> myCarIds = carServices.getBySeller(user.getUserId()).stream()
				.map(Car::getCarId).toList();
		return enquiryRepository.findAll().stream()
				.filter(enq -> myCarIds.contains(enq.getCarId()))
				.toList();
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> deleteEnquiry(@PathVariable int id) {
		enqServices.deleteEnquiry(id);
		return ResponseEntity.ok(java.util.Map.of("message", "Enquiry deleted"));
	}
}