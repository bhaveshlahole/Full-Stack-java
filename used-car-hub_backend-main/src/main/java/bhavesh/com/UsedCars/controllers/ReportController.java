package bhavesh.com.UsedCars.controllers;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import bhavesh.com.UsedCars.Entity.Report;
import bhavesh.com.UsedCars.security.AuthUtil;
import bhavesh.com.UsedCars.Services.ReportServices;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

	@Autowired
	private ReportServices reportServices;

	@PostMapping
	public ResponseEntity<?> report(@RequestBody Map<String, Object> body) {
		Integer carId = body.get("carId") == null ? null
				: Integer.valueOf(body.get("carId").toString());
		Integer reportedUserId = body.get("reportedUserId") == null ? null
				: Integer.valueOf(body.get("reportedUserId").toString());
		String reason = body.get("reason") == null ? "" : body.get("reason").toString();
		if (reason.isBlank() || (carId == null && reportedUserId == null)) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("message", "reason and carId or reportedUserId are required"));
		}
		Report report = reportServices.add(AuthUtil.currentUserId(), reportedUserId,
				carId, reason);
		return ResponseEntity.status(HttpStatus.CREATED).body(report);
	}
}