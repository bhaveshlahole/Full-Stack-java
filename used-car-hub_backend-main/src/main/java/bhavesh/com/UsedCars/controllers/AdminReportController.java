package bhavesh.com.UsedCars.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import bhavesh.com.UsedCars.Entity.Report;
import bhavesh.com.UsedCars.Services.ReportServices;

@RestController
@RequestMapping("/api/admin/reports")
public class AdminReportController {

	@Autowired
	private ReportServices reportServices;

	@GetMapping
	public List<Map<String, Object>> all(@RequestParam(required = false) String status) {
		return reportServices.all(status);
	}

	@PatchMapping("/{id}/status")
	public ResponseEntity<?> setStatus(@PathVariable int id, @RequestBody Map<String, String> body) {
		String status = body.get("status");
		if (status == null || !(status.equals("REVIEWED") || status.equals("DISMISSED"))) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("message", "status must be REVIEWED or DISMISSED"));
		}
		Report report = reportServices.setStatus(id, status);
		if (report == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("message", "Report not found"));
		}
		return ResponseEntity.ok(report);
	}
}