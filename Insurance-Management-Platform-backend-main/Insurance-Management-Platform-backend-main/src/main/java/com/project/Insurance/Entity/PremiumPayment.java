package com.project.Insurance.Entity;
import jakarta.persistence.*;
import com.project.Insurance.Entity.Policy;
import com.project.Insurance.Enum.PaymentStatus;
import java.time.LocalDate;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import com.project.Insurance.Enum.PaymentStatus;
@Entity
@Table(name = "premium_payments")
@Getter @Setter @NoArgsConstructor
public class PremiumPayment {
	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;

	    @ManyToOne(optional = false)
	    @JoinColumn(name = "policy_id")
	    private Policy policy;

	    @Column(nullable = false, precision = 12, scale = 2)
	    private BigDecimal amount;

	    private LocalDate dueDate;
	    private LocalDate paymentDate;

	    @Enumerated(EnumType.STRING)
	    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

	    @Column(unique = true)
	    private String receiptNumber;

	    private LocalDateTime createdAt = LocalDateTime.now();
	    public void setId(Long id) {
	        this.id = id;
	    }

	    public void setPaymentStatus(PaymentStatus paymentStatus) {
	        this.paymentStatus = paymentStatus;
	    }

	    public void setPaymentDate(LocalDate paymentDate) {
	        this.paymentDate = paymentDate;
	    }

	    public PaymentStatus getPaymentStatus() {
	        return paymentStatus;
	    }

	    public LocalDate getPaymentDate() {
	        return paymentDate;
	    }
	    public Policy getPolicy() {
	        return policy;
	    }

	    public void setPolicy(Policy policy) {
	        this.policy = policy;
	    }

	  

	    public LocalDate getDueDate() {
	        return dueDate;
	    }

	    public void setDueDate(LocalDate dueDate) {
	        this.dueDate = dueDate;
	    }
}
