package bhavesh.com.UsedCars.Services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import bhavesh.com.UsedCars.Entity.Car;
import bhavesh.com.UsedCars.Entity.SavedSearch;
import bhavesh.com.UsedCars.Repository.CarRepository;
import bhavesh.com.UsedCars.Repository.SavedSearchRepository;

@Service
public class SavedSearchServices {

	@Autowired
	private SavedSearchRepository searchRepo;

	@Autowired
	private CarRepository carRepo;

	@Autowired
	private NotificationServices notificationServices;

	public SavedSearch save(int userId, String keyword, String brand, String fuelType, Double minPrice,
			Double maxPrice) {
		SavedSearch search = new SavedSearch();
		search.setUserId(userId);
		search.setKeyword(keyword);
		search.setBrand(brand);
		search.setFuelType(fuelType);
		search.setMinPrice(minPrice);
		search.setMaxPrice(maxPrice);
		return searchRepo.save(search);
	}

	public List<SavedSearch> forUser(int userId) {
		return searchRepo.findByUserIdOrderByCreatedAtDesc(userId);
	}

	public void delete(int searchId) {
		searchRepo.deleteById(searchId);
	}

	public void notifyMatchesFor(Car car) {
		for (SavedSearch search : searchRepo.findAll()) {
			if (matches(car, search)) {
				notificationServices.send(search.getUserId(),
						"New match found: " + car.getBrand() + " " + car.getModel() + " for Rs "
								+ car.getPriceValue(),
						"SAVED_SEARCH");
			}
		}
	}

	private boolean matches(Car car, SavedSearch search) {
		if (search.getBrand() != null && !search.getBrand().isBlank()
				&& !search.getBrand().equalsIgnoreCase(car.getBrand())) {
			return false;
		}
		if (search.getFuelType() != null && !search.getFuelType().isBlank()
				&& !search.getFuelType().equalsIgnoreCase(car.getFuleType())) {
			return false;
		}
		if (search.getKeyword() != null && !search.getKeyword().isBlank()) {
			String kw = search.getKeyword().toLowerCase();
			boolean hit = (car.getBrand() != null && car.getBrand().toLowerCase().contains(kw))
					|| (car.getModel() != null && car.getModel().toLowerCase().contains(kw))
					|| (car.getLocation() != null && car.getLocation().toLowerCase().contains(kw));
			if (!hit) {
				return false;
			}
		}
		Double p = car.getPriceValue();
		if (p != null) {
			if (search.getMinPrice() != null && p < search.getMinPrice()) {
				return false;
			}
			if (search.getMaxPrice() != null && p > search.getMaxPrice()) {
				return false;
			}
		}
		return true;
	}

	public List<SavedSearch> all() {
		return new ArrayList<>(searchRepo.findAllByOrderByCreatedAtDesc());
	}
}