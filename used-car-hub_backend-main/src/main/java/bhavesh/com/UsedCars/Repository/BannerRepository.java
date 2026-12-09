package bhavesh.com.UsedCars.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import bhavesh.com.UsedCars.Entity.Banner;

@Repository
public interface BannerRepository extends JpaRepository<Banner, Integer> {

	List<Banner> findByActiveTrueOrderByBannerIdAsc();

	List<Banner> findAllByOrderByBannerIdDesc();
}