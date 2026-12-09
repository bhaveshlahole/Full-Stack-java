package bhavesh.com.UsedCars.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import bhavesh.com.UsedCars.Entity.Car;
import bhavesh.com.UsedCars.Entity.CarBrand;
import bhavesh.com.UsedCars.Entity.CarLocation;
import bhavesh.com.UsedCars.Entity.Role;
import bhavesh.com.UsedCars.Entity.Setting;
import bhavesh.com.UsedCars.Entity.User;
import bhavesh.com.UsedCars.Repository.CarBrandRepository;
import bhavesh.com.UsedCars.Repository.CarLocationRepository;
import bhavesh.com.UsedCars.Repository.CarRepository;
import bhavesh.com.UsedCars.Repository.SettingRepository;
import bhavesh.com.UsedCars.Repository.UserRepository;

@Component
public class DataSeeder implements CommandLineRunner {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private CarRepository carRepository;

	@Autowired
	private CarBrandRepository brandRepository;

	@Autowired
	private CarLocationRepository locationRepository;

	@Autowired
	private SettingRepository settingRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Value("${seed.admin.password}")
	private String adminPassword;

	@Value("${seed.seller.password}")
	private String sellerPassword;

	@Value("${seed.customer.password}")
	private String customerPassword;

	@Override
	public void run(String... args) {
		seedUser("Rutu", "rutu@usedcarhub.com", "9876500001", adminPassword, Role.ADMIN);
		seedUser("Demo Seller", "seller@usedcarhub.com", "9876500002", sellerPassword, Role.SELLER);
		seedUser("Demo Customer", "customer@usedcarhub.com", "9876500003", customerPassword, Role.CUSTOMER);

		for (Car car : carRepository.findAll()) {
			if (car.getListingStatus() == null || car.getListingStatus().isBlank()) {
				car.setListingStatus("SOLD".equals(car.getLegacyStatus()) ? "SOLD" : "APPROVED");
				if (car.getPriceValue() == null || car.getPriceValue() <= 0) {
					car.setPriceValue(parsePrice(car.getPrice()));
				}
				carRepository.save(car);
			}
		}

		seedSetting("featured_price", "500");
		seedBrands();
		seedLocations();
	}

	private void seedSetting(String key, String value) {
		if (settingRepository.findBySettingKey(key).isEmpty()) {
			Setting setting = new Setting();
			setting.setSettingKey(key);
			setting.setSettingValue(value);
			settingRepository.save(setting);
		}
	}

	private void seedBrands() {
		String[] brands = { "Maruti Suzuki", "Hyundai", "Tata", "Mahindra", "Honda",
				"Toyota", "Kia", "Renault", "Volkswagen", "Ford" };
		for (String name : brands) {
			if (brandRepository.findByNameIgnoreCase(name).isEmpty()) {
				CarBrand brand = new CarBrand();
				brand.setName(name);
				brandRepository.save(brand);
			}
		}
	}

	private void seedLocations() {
		String[] locations = { "Mumbai", "Delhi", "Bengaluru", "Pune", "Hyderabad",
				"Chennai", "Kolkata", "Ahmedabad", "Jaipur", "Surat" };
		for (String name : locations) {
			if (locationRepository.findByNameIgnoreCase(name).isEmpty()) {
				CarLocation location = new CarLocation();
				location.setName(name);
				locationRepository.save(location);
			}
		}
	}

	private void seedUser(String name, String email, String phone, String rawPassword, Role role) {
		if (userRepository.findByEmail(email).isEmpty()) {
			User user = new User();
			user.setName(name);
			user.setEmail(email);
			user.setPhone(phone);
			user.setPassword(passwordEncoder.encode(rawPassword));
			user.setRole(role);
			userRepository.save(user);
		}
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