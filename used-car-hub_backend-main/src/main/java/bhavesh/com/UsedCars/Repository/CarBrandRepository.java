package bhavesh.com.UsedCars.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import bhavesh.com.UsedCars.Entity.CarBrand;

@Repository
public interface CarBrandRepository extends JpaRepository<CarBrand, Integer> {

	java.util.Optional<CarBrand> findByNameIgnoreCase(String name);
}