package bhavesh.com.UsedCars.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import bhavesh.com.UsedCars.Entity.Banner;
import bhavesh.com.UsedCars.Services.BannerServices;
import bhavesh.com.UsedCars.Services.FileStorageService;

@RestController
@RequestMapping("/api/banners")
public class BannerController {

	@Autowired
	private BannerServices bannerServices;

	@Autowired
	private FileStorageService fileStorageService;

	@GetMapping
	public List<Banner> activeBanners() {
		return bannerServices.activeBanners();
	}

	@GetMapping("/all")
	public List<Banner> allBanners() {
		return bannerServices.allBanners();
	}

	@PostMapping
	public ResponseEntity<?> save(@RequestParam("title") String title,
			@RequestParam(value = "linkUrl", required = false) String linkUrl,
			@RequestParam("image") MultipartFile image) {
		if (title == null || title.isBlank() || image.isEmpty()) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("message", "title and image are required"));
		}
		String fileName = fileStorageService.storeFile(image);

		Banner banner = new Banner();
		banner.setTitle(title);
		banner.setImageUrl("/uploads/" + fileName);
		banner.setLinkUrl(linkUrl == null || linkUrl.isBlank() ? null : linkUrl);
		banner.setActive(true);
		return ResponseEntity.status(HttpStatus.CREATED).body(bannerServices.save(banner));
	}

	@PatchMapping("/{id}/active")
	public ResponseEntity<?> setActive(@PathVariable int id, @RequestBody Map<String, Object> body) {
		Banner banner = bannerServices.setActive(id, Boolean.TRUE.equals(body.get("active")));
		if (banner == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("message", "Banner not found"));
		}
		return ResponseEntity.ok(banner);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> delete(@PathVariable int id) {
		bannerServices.delete(id);
		return ResponseEntity.ok(Map.of("message", "Banner deleted"));
	}
}