package bhavesh.com.UsedCars.Entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name ="enquiries")
public class Enquiry {
	
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	
    @Column(name = "enquiryid") 
	private int enquiryId;
	
	@Column(name="enquirydate")
	private LocalDate enquiryDate ;
	

	@Column(name="customername",nullable=false)
	private String customerName;
	
	@Column(nullable=false)
	private String mobile;
	
    private String remark;

	public int getEnquiryId() {
		return enquiryId;
	}

	public void setEnquiryId(int enquiryId) {
		this.enquiryId = enquiryId;
	}

	public LocalDate getEnquiryDate() {
		return enquiryDate;
	}

	public void setEnquiryDate(LocalDate enquiryDate) {
		this.enquiryDate = enquiryDate;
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
    
	public String getremark() {
		return remark;
	}

	public void setremark(String remark) {
		this.remark = remark;
	}
	
	@Column(name = "carid", nullable = false)
	private int carId;

	public int getCarId() {
	    return carId;
	}

	public void setCarId(int carId) {
	    this.carId = carId;
	}
	public String getRemark() {
	    return remark;
	}

	public void setRemark(String remark) {
	    this.remark = remark;
	}
	
	
}



