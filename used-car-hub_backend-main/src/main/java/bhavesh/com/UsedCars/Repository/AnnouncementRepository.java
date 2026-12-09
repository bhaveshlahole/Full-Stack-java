package bhavesh.com.UsedCars.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import bhavesh.com.UsedCars.Entity.Announcement;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Integer> {

	List<Announcement> findAllByOrderByCreatedAtDesc();
}