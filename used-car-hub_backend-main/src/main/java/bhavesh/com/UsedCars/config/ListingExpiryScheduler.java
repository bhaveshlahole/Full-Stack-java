package bhavesh.com.UsedCars.config;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import bhavesh.com.UsedCars.Entity.Car;
import bhavesh.com.UsedCars.Services.CarServices;
import bhavesh.com.UsedCars.Services.NotificationServices;

@Component
public class ListingExpiryScheduler {

	private static final int EXPIRY_DAYS = 60;

	@Autowired
	private CarServices carServices;

	@Autowired
	private NotificationServices notificationServices;

	@Scheduled(cron = "0 0 3 * * *")
	public void expireOldListings() {
		List<Car> active = carServices.getByStatus("APPROVED");
		LocalDate cutoff = LocalDate.now().minusDays(EXPIRY_DAYS);
		int expired = 0;
		for (Car car : active) {
			LocalDate start = car.getApprovedAt() == null ? car.getCreatedAt() : car.getApprovedAt();
			if (start.isBefore(cutoff)) {
				car.setListingStatus("EXPIRED");
				carServices.updateCar(car);
				if (car.getSeller() != null) {
					notificationServices.send(car.getSeller().getUserId(),
							"Your listing " + car.getBrand() + " " + car.getModel()
									+ " has expired after " + EXPIRY_DAYS
									+ " days. Repost it to get it live again.",
							"LISTING_EXPIRED");
				}
				expired++;
			}
		}
		if (expired > 0) {
			System.out.println("[SCHEDULER] expired " + expired + " listings");
		}
	}
}