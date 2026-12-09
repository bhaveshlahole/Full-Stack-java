package bhavesh.com.UsedCars.Services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import bhavesh.com.UsedCars.Entity.SellerReview;
import bhavesh.com.UsedCars.Entity.User;
import bhavesh.com.UsedCars.Repository.SellerReviewRepository;
import bhavesh.com.UsedCars.Repository.UserRepository;

@Service
public class ReviewServices {

	@Autowired
	private SellerReviewRepository reviewRepo;

	@Autowired
	private UserRepository userRepo;

	public SellerReview add(int reviewerId, int sellerId, int rating, String comment) {
		SellerReview review = new SellerReview();
		review.setReviewerId(reviewerId);
		review.setSellerId(sellerId);
		review.setRating(rating);
		review.setComment(comment);
		return reviewRepo.save(review);
	}

	public List<Map<String, Object>> forSeller(int sellerId) {
		List<SellerReview> reviews = reviewRepo.findBySellerIdOrderByCreatedAtDesc(sellerId);
		return decorate(reviews);
	}

	public List<Map<String, Object>> all() {
		return decorate(reviewRepo.findAll());
	}

	public Map<String, Object> summary(int sellerId) {
		Map<String, Object> summary = new HashMap<>();
		summary.put("average", reviewRepo.averageRatingForSeller(sellerId) == null ? 0
				: Math.round(reviewRepo.averageRatingForSeller(sellerId) * 10) / 10.0);
		summary.put("count", reviewRepo.findBySellerIdOrderByCreatedAtDesc(sellerId).size());
		return summary;
	}

	public void delete(int reviewId) {
		reviewRepo.deleteById(reviewId);
	}

	private List<Map<String, Object>> decorate(List<SellerReview> reviews) {
		java.util.ArrayList<Map<String, Object>> result = new java.util.ArrayList<>();
		for (SellerReview r : reviews) {
			Map<String, Object> map = new HashMap<>();
			map.put("reviewId", r.getReviewId());
			map.put("sellerId", r.getSellerId());
			map.put("rating", r.getRating());
			map.put("comment", r.getComment());
			map.put("createdAt", r.getCreatedAt());
			User reviewer = userRepo.findById(r.getReviewerId()).orElse(null);
			map.put("reviewerName", reviewer == null ? "Unknown" : reviewer.getName());
			result.add(map);
		}
		return result;
	}
}