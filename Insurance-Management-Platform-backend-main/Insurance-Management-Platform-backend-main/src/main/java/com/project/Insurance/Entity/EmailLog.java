package com.project.Insurance.Entity;
import jakarta.persistence.*;
import com.project.Insurance.Enum.PaymentStatus;
import lombok.*;
import java.time.LocalDateTime;
//EmailLog.java
import com.project.Insurance.Enum.EmailStatus;

@Entity
@Table(name = "email_logs")
@Getter @Setter @NoArgsConstructor
public class EmailLog {
	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;

	    @ManyToOne
	    @JoinColumn(name = "user_id")
	    private User user;

	    @Column(nullable = false)
	    private String recipientEmail;

	    @Column(nullable = false)
	    private String subject;

	    @Enumerated(EnumType.STRING)
	    private EmailStatus status = EmailStatus.QUEUED;

	    @Column(columnDefinition = "TEXT")
	    private String errorMessage;

	    private LocalDateTime sentAt;
	    private LocalDateTime createdAt = LocalDateTime.now();
}
