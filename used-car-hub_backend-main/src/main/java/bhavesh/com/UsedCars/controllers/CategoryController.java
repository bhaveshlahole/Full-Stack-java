package bhavesh.com.UsedCars.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import bhavesh.com.UsedCars.Entity.CarBrand;
import bhavesh.com.UsedCars.Entity.CarLocation;
import bhavesh.com.UsedCars.Services.CategoryServices;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

	@Autowired
	private CategoryServices categoryServices;

	@GetMapping("/brands")
	public List<CarBrand> brands() {
		return categoryServices.brands();
	}

	@GetMapping("/locations")
	public List<CarLocation> locations() {
		return categoryServices.locations();
	}
}