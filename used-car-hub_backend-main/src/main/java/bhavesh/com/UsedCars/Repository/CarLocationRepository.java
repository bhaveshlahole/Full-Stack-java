package bhavesh.com.UsedCars.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import bhavesh.com.UsedCars.Entity.CarLocation;

@Repository
public interface CarLocationRepository extends JpaRepository<CarLocation, Integer> {

	java.util.Optional<CarLocation> findByNameIgnoreCase(String name);
}