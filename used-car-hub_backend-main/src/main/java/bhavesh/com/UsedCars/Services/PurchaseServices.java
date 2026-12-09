package bhavesh.com.UsedCars.Services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import bhavesh.com.UsedCars.Entity.Car;
import bhavesh.com.UsedCars.Entity.Purchase;
import bhavesh.com.UsedCars.Repository.CarRepository;
import bhavesh.com.UsedCars.Repository.PurchaseRepository;

@Service
public class PurchaseServices {

	@Autowired
	private PurchaseRepository purchaseRepo;

	@Autowired
	private CarRepository carRepository;

	public void addPurchase(Purchase purchase) {
		purchaseRepo.save(purchase);
	}

	public List<Purchase> getAllPurchases() {
		return purchaseRepo.findAll();
	}

	public List<Purchase> forSeller(int sellerId) {
		List<Car> myCars = carRepository.findBySellerUserId(sellerId);
		return purchaseRepo.findAll().stream()
				.filter(p -> myCars.stream().anyMatch(c -> c.getCarId() == p.getCarId()))
				.toList();
	}
}