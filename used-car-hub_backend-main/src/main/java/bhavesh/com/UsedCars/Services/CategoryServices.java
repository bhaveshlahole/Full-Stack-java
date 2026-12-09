package bhavesh.com.UsedCars.Services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import bhavesh.com.UsedCars.Entity.CarBrand;
import bhavesh.com.UsedCars.Entity.CarLocation;
import bhavesh.com.UsedCars.Repository.CarBrandRepository;
import bhavesh.com.UsedCars.Repository.CarLocationRepository;

@Service
public class CategoryServices {

	@Autowired
	private CarBrandRepository brandRepo;

	@Autowired
	private CarLocationRepository locationRepo;

	public List<CarBrand> brands() {
		return brandRepo.findAll();
	}

	public CarBrand addBrand(String name) {
		if (brandRepo.findByNameIgnoreCase(name).isPresent()) {
			throw new IllegalArgumentException("Brand already exists");
		}
		CarBrand brand = new CarBrand();
		brand.setName(name);
		return brandRepo.save(brand);
	}

	public CarBrand updateBrand(int id, String name) {
		CarBrand brand = brandRepo.findById(id).orElse(null);
		if (brand == null) {
			return null;
		}
		brand.setName(name);
		return brandRepo.save(brand);
	}

	public void deleteBrand(int id) {
		brandRepo.deleteById(id);
	}

	public List<CarLocation> locations() {
		return locationRepo.findAll();
	}

	public CarLocation addLocation(String name) {
		if (locationRepo.findByNameIgnoreCase(name).isPresent()) {
			throw new IllegalArgumentException("Location already exists");
		}
		CarLocation location = new CarLocation();
		location.setName(name);
		return locationRepo.save(location);
	}

	public CarLocation updateLocation(int id, String name) {
		CarLocation location = locationRepo.findById(id).orElse(null);
		if (location == null) {
			return null;
		}
		location.setName(name);
		return locationRepo.save(location);
	}

	public void deleteLocation(int id) {
		locationRepo.deleteById(id);
	}
}