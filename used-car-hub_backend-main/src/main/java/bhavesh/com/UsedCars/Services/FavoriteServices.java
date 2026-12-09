package bhavesh.com.UsedCars.Services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import bhavesh.com.UsedCars.Entity.Favorite;
import bhavesh.com.UsedCars.Repository.FavoriteRepository;

@Service
public class FavoriteServices {

	@Autowired
	private FavoriteRepository favoriteRepo;

	public void addFavorite(int userId, int carId) {
		if (!favoriteRepo.existsByUserIdAndCarId(userId, carId)) {
			Favorite favorite = new Favorite();
			favorite.setUserId(userId);
			favorite.setCarId(carId);
			favoriteRepo.save(favorite);
		}
	}

	public void removeFavorite(int userId, int carId) {
		favoriteRepo.deleteByUserIdAndCarId(userId, carId);
	}

	public List<Favorite> getFavorites(int userId) {
		return favoriteRepo.findByUserId(userId);
	}

	public boolean isFavorite(int userId, int carId) {
		return favoriteRepo.existsByUserIdAndCarId(userId, carId);
	}
}