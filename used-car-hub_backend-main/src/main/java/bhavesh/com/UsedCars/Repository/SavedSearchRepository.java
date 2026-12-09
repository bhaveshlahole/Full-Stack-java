package bhavesh.com.UsedCars.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import bhavesh.com.UsedCars.Entity.SavedSearch;

@Repository
public interface SavedSearchRepository extends JpaRepository<SavedSearch, Integer> {

	List<SavedSearch> findByUserIdOrderByCreatedAtDesc(int userId);

	List<SavedSearch> findAllByOrderByCreatedAtDesc();
}