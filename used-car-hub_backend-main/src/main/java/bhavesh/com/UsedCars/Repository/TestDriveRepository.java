package bhavesh.com.UsedCars.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import bhavesh.com.UsedCars.Entity.TestDrive;

@Repository
public interface TestDriveRepository extends JpaRepository<TestDrive, Integer> {

	List<TestDrive> findAllByOrderByCreatedAtDesc();
}