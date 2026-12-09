package bhavesh.com.UsedCars.Services;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import bhavesh.com.UsedCars.Entity.Car;
import bhavesh.com.UsedCars.Entity.CarImage;
import bhavesh.com.UsedCars.Entity.User;
import bhavesh.com.UsedCars.Repository.CarImageRepository;
import bhavesh.com.UsedCars.Repository.CarRepository;
import jakarta.persistence.criteria.Predicate;

@Service
public class CarServices {

	@Autowired
	private CarRepository carRepo;

	@Autowired
	private SavedSearchServices savedSearchServices;

	@Autowired
	private CarImageRepository carImageRepo;

	@Autowired
	private FileStorageService fileStorageService;

	public Car addNewCar(Car car, User seller, MultipartFile[] images) {
		car.setSeller(seller);
		car.setPriceValue(parsePrice(car.getPrice()));
		car.setListingStatus("APPROVED");
		car.setApprovedAt(java.time.LocalDate.now());
		car.setCreatedAt(java.time.LocalDate.now());
		if (images != null && images.length > 0) {
			car.setImageUrl(fileStorageService.storeFile(images[0]));
		}
		Car saved = carRepo.save(car);
		saveImages(saved.getCarId(), images);
		savedSearchServices.notifyMatchesFor(saved);
		return saved;
	}

	public void saveImages(int carId, MultipartFile[] images) {
		if (images == null) {
			return;
		}
		for (MultipartFile image : images) {
			String fileName = fileStorageService.storeFile(image);
			if (fileName != null) {
				CarImage carImage = new CarImage();
				carImage.setCarId(carId);
				carImage.setImageUrl(fileName);
				carImageRepo.save(carImage);
			}
		}
	}

	public void replaceImages(Car car, MultipartFile[] images) {
		for (CarImage img : carImageRepo.findByCarId(car.getCarId())) {
			fileStorageService.deleteFile(img.getImageUrl());
		}
		carImageRepo.deleteByCarId(car.getCarId());
		fileStorageService.deleteFile(car.getImageUrl());
		car.setImageUrl(null);
		if (images != null && images.length > 0) {
			car.setImageUrl(fileStorageService.storeFile(images[0]));
		}
		saveImages(car.getCarId(), images);
	}

	public List<CarImage> getImages(int carId) {
		return carImageRepo.findByCarId(carId);
	}

	public Car updateCar(Car car) {
		car.setPriceValue(parsePrice(car.getPrice()));
		return carRepo.save(car);
	}

	public void deleteCar(int id) {
		Car car = carRepo.findById(id).orElse(null);
		if (car != null) {
			fileStorageService.deleteFile(car.getImageUrl());
			for (CarImage img : carImageRepo.findByCarId(id)) {
				fileStorageService.deleteFile(img.getImageUrl());
			}
		}
		carImageRepo.deleteByCarId(id);
		carRepo.deleteById(id);
	}

	public Car getCarById(int id) {
		return carRepo.findById(id).orElse(null);
	}

	public void incrementViews(int id) {
		carRepo.findById(id).ifPresent(car -> {
			car.setViews(car.getViews() + 1);
			carRepo.save(car);
		});
	}

	public List<Car> getBySeller(int userId) {
		return carRepo.findBySellerUserId(userId);
	}

	public List<Car> getAllCars() {
		return carRepo.findAll();
	}

	public List<Car> getByStatus(String listingStatus) {
		return carRepo.findByListingStatus(listingStatus);
	}

	public Page<Car> searchCars(String keyword, String brand, String model,
			Double minPrice, Double maxPrice, Integer minYear, Integer maxYear,
			String location, String fuelType, String transmission, Integer maxKm,
			String sort, int page, int size) {

		Specification<Car> spec = (root, query, cb) -> {
			Predicate p = cb.equal(root.get("listingStatus"), "APPROVED");
			if (keyword != null && !keyword.isBlank()) {
				String like = "%" + keyword.toLowerCase() + "%";
				p = cb.and(p, cb.or(
						cb.like(cb.lower(root.get("brand")), like),
						cb.like(cb.lower(root.get("model")), like)));
			}
			if (brand != null && !brand.isBlank()) {
				p = cb.and(p, cb.equal(cb.lower(root.get("brand")), brand.toLowerCase()));
			}
			if (model != null && !model.isBlank()) {
				p = cb.and(p, cb.like(cb.lower(root.get("model")),
						"%" + model.toLowerCase() + "%"));
			}
			if (minPrice != null) {
				p = cb.and(p, cb.greaterThanOrEqualTo(root.get("priceValue"), minPrice));
			}
			if (maxPrice != null) {
				p = cb.and(p, cb.lessThanOrEqualTo(root.get("priceValue"), maxPrice));
			}
			if (minYear != null) {
				p = cb.and(p, cb.greaterThanOrEqualTo(root.get("mfgYear"), minYear));
			}
			if (maxYear != null) {
				p = cb.and(p, cb.lessThanOrEqualTo(root.get("mfgYear"), maxYear));
			}
			if (location != null && !location.isBlank()) {
				p = cb.and(p, cb.equal(cb.lower(root.get("location")), location.toLowerCase()));
			}
			if (fuelType != null && !fuelType.isBlank()) {
				p = cb.and(p, cb.equal(cb.lower(root.get("fuleType")), fuelType.toLowerCase()));
			}
			if (transmission != null && !transmission.isBlank()) {
				p = cb.and(p, cb.equal(cb.lower(root.get("transmission")), transmission.toLowerCase()));
			}
			if (maxKm != null) {
				p = cb.and(p, cb.lessThanOrEqualTo(root.get("kilometers"), maxKm));
			}
			return p;
		};

		Sort sortBy = switch (sort == null ? "" : sort) {
			case "price_asc" -> Sort.by(Sort.Direction.ASC, "priceValue");
			case "price_desc" -> Sort.by(Sort.Direction.DESC, "priceValue");
			case "year_desc" -> Sort.by(Sort.Direction.DESC, "mfgYear");
			case "km_asc" -> Sort.by(Sort.Direction.ASC, "kilometers");
			default -> Sort.by(Sort.Direction.DESC, "createdAt");
		};

		Pageable pageable = PageRequest.of(Math.max(page, 0), size, sortBy);
		return carRepo.findAll(spec, pageable);
	}

	public List<Car> getFeaturedCars() {
		return carRepo.findByListingStatusAndFeaturedTrue("APPROVED");
	}

	public List<Car> getLatestCars(int limit) {
		Pageable pageable = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createdAt"));
		return carRepo.findByListingStatusOrderByCreatedAtDesc("APPROVED").stream()
				.limit(limit).toList();
	}

	public List<Map<String, Object>> getPopularBrands(int limit) {
		Map<String, Long> counts = new LinkedHashMap<>();
		for (Car car : carRepo.findByListingStatus("APPROVED")) {
			counts.merge(car.getBrand(), 1L, Long::sum);
		}
		return counts.entrySet().stream()
				.sorted(Map.Entry.<String, Long>comparingByValue().reversed())
				.limit(limit)
				.map(e -> {
					Map<String, Object> m = new LinkedHashMap<>();
					m.put("brand", e.getKey());
					m.put("count", e.getValue());
					return m;
				})
				.toList();
	}

	public List<String> getDistinctBrands() {
		Set<String> brands = new LinkedHashSet<>();
		for (Car car : carRepo.findByListingStatus("APPROVED")) {
			if (car.getBrand() != null && !car.getBrand().isBlank()) {
				brands.add(car.getBrand());
			}
		}
		return List.copyOf(brands);
	}

	public List<String> getDistinctLocations() {
		Set<String> locations = new LinkedHashSet<>();
		for (Car car : carRepo.findAll()) {
			if (car.getLocation() != null && !car.getLocation().isBlank()) {
				locations.add(car.getLocation());
			}
		}
		return List.copyOf(locations);
	}

	public long countByStatus(String listingStatus) {
		return carRepo.findByListingStatus(listingStatus).size();
	}

	private double parsePrice(String price) {
		if (price == null) {
			return 0;
		}
		try {
			return Double.parseDouble(price.replaceAll("[^0-9.]", ""));
		} catch (NumberFormatException e) {
			return 0;
		}
	}
}