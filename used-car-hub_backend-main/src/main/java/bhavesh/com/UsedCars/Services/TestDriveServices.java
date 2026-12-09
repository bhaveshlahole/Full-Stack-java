package bhavesh.com.UsedCars.Services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import bhavesh.com.UsedCars.Entity.Car;
import bhavesh.com.UsedCars.Entity.TestDrive;
import bhavesh.com.UsedCars.Repository.CarRepository;
import bhavesh.com.UsedCars.Repository.TestDriveRepository;

@Service
public class TestDriveServices {

	@Autowired
	private TestDriveRepository testDriveRepo;

	@Autowired
	private CarRepository carRepository;

	public TestDrive bookTestDrive(TestDrive testDrive) {
		return testDriveRepo.save(testDrive);
	}

	public List<TestDrive> getAll() {
		return testDriveRepo.findAllByOrderByCreatedAtDesc();
	}

	public List<TestDrive> forSeller(int sellerId) {
		List<Car> myCars = carRepository.findBySellerUserId(sellerId);
		return testDriveRepo.findAllByOrderByCreatedAtDesc().stream()
				.filter(td -> myCars.stream().anyMatch(c -> c.getCarId() == td.getCarId()))
				.toList();
	}

	public TestDrive updateStatus(int id, String status) {
		TestDrive testDrive = testDriveRepo.findById(id).orElse(null);
		if (testDrive == null) {
			return null;
		}
		testDrive.setStatus(status);
		return testDriveRepo.save(testDrive);
	}
}