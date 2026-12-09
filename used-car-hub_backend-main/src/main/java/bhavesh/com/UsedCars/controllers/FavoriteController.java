package bhavesh.com.UsedCars.controllers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import bhavesh.com.UsedCars.Entity.Car;
import bhavesh.com.UsedCars.Entity.Favorite;
import bhavesh.com.UsedCars.security.AuthUtil;
import bhavesh.com.UsedCars.Services.CarServices;
import bhavesh.com.UsedCars.Services.FavoriteServices;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

	@Autowired
	private FavoriteServices favoriteServices;

	@Autowired
	private CarServices carServices;

	@GetMapping
	public ResponseEntity<?> getFavorites() {
		List<Favorite> favorites = favoriteServices.getFavorites(AuthUtil.currentUserId());
		List<Car> cars = new ArrayList<>();
		for (Favorite favorite : favorites) {
			Car car = carServices.getCarById(favorite.getCarId());
			if (car != null) {
				cars.add(car);
			}
		}
		return ResponseEntity.ok(cars);
	}

	@PostMapping("/{carId}")
	public ResponseEntity<?> addFavorite(@PathVariable int carId) {
		if (carServices.getCarById(carId) == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("message", "Car not found"));
		}
		favoriteServices.addFavorite(AuthUtil.currentUserId(), carId);
		return ResponseEntity.ok(Map.of("message", "Added to favorites"));
	}

	@DeleteMapping("/{carId}")
	public ResponseEntity<?> removeFavorite(@PathVariable int carId) {
		favoriteServices.removeFavorite(AuthUtil.currentUserId(), carId);
		return ResponseEntity.ok(Map.of("message", "Removed from favorites"));
	}
}