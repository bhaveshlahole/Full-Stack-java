package bhavesh.com.UsedCars.Entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "reports")
public class Report {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "reportid")
	private int reportId;

	@Column(name = "reporterid", nullable = false)
	private int reporterId;

	@Column(name = "reporteduserid")
	private Integer reportedUserId;

	@Column(name = "carid")
	private Integer carId;

	@Column(nullable = false)
	private String reason;

	@Column(nullable = false)
	private String status = "PENDING";

	@Column(name = "createdat")
	private LocalDate createdAt = LocalDate.now();

	public int getReportId() {
		return reportId;
	}

	public void setReportId(int reportId) {
		this.reportId = reportId;
	}

	public int getReporterId() {
		return reporterId;
	}

	public void setReporterId(int reporterId) {
		this.reporterId = reporterId;
	}

	public Integer getReportedUserId() {
		return reportedUserId;
	}

	public void setReportedUserId(Integer reportedUserId) {
		this.reportedUserId = reportedUserId;
	}

	public Integer getCarId() {
		return carId;
	}

	public void setCarId(Integer carId) {
		this.carId = carId;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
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