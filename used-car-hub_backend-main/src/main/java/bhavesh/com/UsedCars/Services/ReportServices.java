package bhavesh.com.UsedCars.Services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import bhavesh.com.UsedCars.Entity.Car;
import bhavesh.com.UsedCars.Entity.Report;
import bhavesh.com.UsedCars.Entity.User;
import bhavesh.com.UsedCars.Repository.CarRepository;
import bhavesh.com.UsedCars.Repository.ReportRepository;
import bhavesh.com.UsedCars.Repository.UserRepository;

@Service
public class ReportServices {

	@Autowired
	private ReportRepository reportRepo;

	@Autowired
	private UserRepository userRepo;

	@Autowired
	private CarRepository carRepo;

	public Report add(int reporterId, Integer reportedUserId, Integer carId, String reason) {
		Report report = new Report();
		report.setReporterId(reporterId);
		report.setReportedUserId(reportedUserId);
		report.setCarId(carId);
		report.setReason(reason);
		return reportRepo.save(report);
	}

	public List<Map<String, Object>> all(String status) {
		List<Report> reports = (status == null || status.isBlank())
				? reportRepo.findAllByOrderByCreatedAtDesc()
				: reportRepo.findByStatusOrderByCreatedAtDesc(status);
		List<Map<String, Object>> result = new ArrayList<>();
		for (Report r : reports) {
			Map<String, Object> map = new HashMap<>();
			map.put("reportId", r.getReportId());
			map.put("reason", r.getReason());
			map.put("status", r.getStatus());
			map.put("createdAt", r.getCreatedAt());
			User reporter = userRepo.findById(r.getReporterId()).orElse(null);
			map.put("reporterName", reporter == null ? "Unknown" : reporter.getName());
			User reported = r.getReportedUserId() == null ? null
					: userRepo.findById(r.getReportedUserId()).orElse(null);
			map.put("reportedUserName", reported == null ? null : reported.getName());
			map.put("reportedUserId", r.getReportedUserId());
			Car car = r.getCarId() == null ? null : carRepo.findById(r.getCarId()).orElse(null);
			map.put("carId", r.getCarId());
			map.put("carTitle", car == null ? null : car.getBrand() + " " + car.getModel());
			result.add(map);
		}
		return result;
	}

	public Report setStatus(int reportId, String status) {
		Report report = reportRepo.findById(reportId).orElse(null);
		if (report == null) {
			return null;
		}
		report.setStatus(status);
		return reportRepo.save(report);
	}
}