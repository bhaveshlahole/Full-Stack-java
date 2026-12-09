package bhavesh.com.UsedCars.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import bhavesh.com.UsedCars.Entity.Report;

@Repository
public interface ReportRepository extends JpaRepository<Report, Integer> {

	List<Report> findByStatusOrderByCreatedAtDesc(String status);

	List<Report> findAllByOrderByCreatedAtDesc();
}