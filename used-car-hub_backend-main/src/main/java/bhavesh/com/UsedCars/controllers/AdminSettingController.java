package bhavesh.com.UsedCars.controllers;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import bhavesh.com.UsedCars.Services.SettingServices;

@RestController
@RequestMapping("/api/admin/settings")
public class AdminSettingController {

	@Autowired
	private SettingServices settingServices;

	@GetMapping
	public Map<String, Object> settings() {
		Map<String, Object> settings = new LinkedHashMap<>();
		settings.put("featuredPrice", settingServices.getDouble("featured_price", 500));
		return settings;
	}

	@PutMapping
	public ResponseEntity<?> update(@RequestBody Map<String, Object> body) {
		if (body.get("featuredPrice") != null) {
			settingServices.set("featured_price", body.get("featuredPrice").toString());
		}
		return ResponseEntity.ok(settings());
	}
}