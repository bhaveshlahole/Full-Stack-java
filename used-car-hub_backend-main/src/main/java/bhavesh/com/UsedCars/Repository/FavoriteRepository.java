package bhavesh.com.UsedCars.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import bhavesh.com.UsedCars.Entity.Favorite;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Integer> {

	List<Favorite> findByUserId(int userId);

	Optional<Favorite> findByUserIdAndCarId(int userId, int carId);

	void deleteByUserIdAndCarId(int userId, int carId);

	boolean existsByUserIdAndCarId(int userId, int carId);
}