package bhavesh.com.UsedCars.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import bhavesh.com.UsedCars.Entity.Car;

@Repository
public interface CarRepository extends JpaRepository<Car, Integer>, JpaSpecificationExecutor<Car> {

	List<Car> findByListingStatus(String listingStatus);

	List<Car> findByListingStatusOrderByCreatedAtDesc(String listingStatus);

	List<Car> findByListingStatusAndFeaturedTrue(String listingStatus);

	List<Car> findBySellerUserId(int userId);
}