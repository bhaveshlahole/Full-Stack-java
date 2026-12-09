package bhavesh.com.UsedCars.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import bhavesh.com.UsedCars.Entity.CarImage;

@Repository
public interface CarImageRepository extends JpaRepository<CarImage, Integer> {

	List<CarImage> findByCarId(int carId);

	void deleteByCarId(int carId);
}