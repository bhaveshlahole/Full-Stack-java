package bhavesh.com.UsedCars.Services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import bhavesh.com.UsedCars.Entity.Banner;
import bhavesh.com.UsedCars.Repository.BannerRepository;

@Service
public class BannerServices {

	@Autowired
	private BannerRepository bannerRepo;

	public List<Banner> activeBanners() {
		return bannerRepo.findByActiveTrueOrderByBannerIdAsc();
	}

	public List<Banner> allBanners() {
		return bannerRepo.findAllByOrderByBannerIdDesc();
	}

	public Banner save(Banner banner) {
		return bannerRepo.save(banner);
	}

	public Banner setActive(int id, boolean active) {
		Banner banner = bannerRepo.findById(id).orElse(null);
		if (banner == null) {
			return null;
		}
		banner.setActive(active);
		return bannerRepo.save(banner);
	}

	public void delete(int id) {
		bannerRepo.deleteById(id);
	}
}