package bhavesh.com.UsedCars.Services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import bhavesh.com.UsedCars.Entity.Enquiry;
import bhavesh.com.UsedCars.Repository.EnquiryRepository;

@Service
public class EnquiryServices {
	
	@Autowired
	private EnquiryRepository enqRepo ;
	
	public Enquiry addNewEnquiry(Enquiry enq)
	{
		return enqRepo.save(enq);
	}
	 public List<Enquiry> getAllEnquiry() {
	        return enqRepo.findAll();
	    }
	 public void deleteEnquiry(int id) {
		    enqRepo.deleteById(id);
		}

}
