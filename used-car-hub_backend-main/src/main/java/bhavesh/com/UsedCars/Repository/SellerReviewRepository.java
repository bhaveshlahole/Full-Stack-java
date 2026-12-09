package bhavesh.com.UsedCars.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import bhavesh.com.UsedCars.Entity.SellerReview;

@Repository
public interface SellerReviewRepository extends JpaRepository<SellerReview, Integer> {

	List<SellerReview> findBySellerIdOrderByCreatedAtDesc(int sellerId);

	List<SellerReview> findByReviewerId(int reviewerId);

	@Query("select avg(r.rating) from SellerReview r where r.sellerId = ?1")
	Double averageRatingForSeller(int sellerId);
}