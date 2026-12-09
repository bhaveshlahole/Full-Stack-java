package bhavesh.com.UsedCars.Entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "testdrives")
public class TestDrive {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "testdriveid")
	private int testDriveId;

	@Column(name = "userid", nullable = false)
	private int userId;

	@Column(name = "carid", nullable = false)
	private int carId;

	@Column(name = "customer_name", nullable = false)
	private String customerName;

	@Column(nullable = false)
	private String mobile;

	@Column(name = "preferred_date", nullable = false)
	private LocalDate preferredDate;

	@Column(name = "preferred_time")
	private String preferredTime;

	private String location;

	@Column(nullable = false)
	private String status = "PENDING";

	@Column(name = "createdat")
	private LocalDate createdAt = LocalDate.now();

	public int getTestDriveId() {
		return testDriveId;
	}

	public void setTestDriveId(int testDriveId) {
		this.testDriveId = testDriveId;
	}

	public int getUserId() {
		return userId;
	}

	public void setUserId(int userId) {
		this.userId = userId;
	}

	public int getCarId() {
		return carId;
	}

	public void setCarId(int carId) {
		this.carId = carId;
	}

	public String getCustomerName() {
		return customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public LocalDate getPreferredDate() {
		return preferredDate;
	}

	public void setPreferredDate(LocalDate preferredDate) {
		this.preferredDate = preferredDate;
	}

	public String getPreferredTime() {
		return preferredTime;
	}

	public void setPreferredTime(String preferredTime) {
		this.preferredTime = preferredTime;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public LocalDate getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDate createdAt) {
		this.createdAt = createdAt;
	}
}