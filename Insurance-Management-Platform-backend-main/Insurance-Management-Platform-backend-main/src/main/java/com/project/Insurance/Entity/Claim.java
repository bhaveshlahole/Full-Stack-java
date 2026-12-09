package com.project.Insurance.Entity;

import jakarta.persistence.*;
import com.project.Insurance.Enum.ClaimStatus;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "claims")
public class Claim {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "policy_id")
    private Policy policy;

    @ManyToOne
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy;

    @ManyToOne
    @JoinColumn(name = "assigned_agent_id")
    private User assignedAgent;

    public User getAssignedAgent() {
        return assignedAgent;
    }

    public void setAssignedAgent(User assignedAgent) {
        this.assignedAgent = assignedAgent;
    }

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal claimAmount;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String reason;

    @Enumerated(EnumType.STRING)
    private ClaimStatus status = ClaimStatus.SUBMITTED;

    @Column(columnDefinition = "TEXT")
    private String reviewNotes;

    private LocalDateTime submittedAt = LocalDateTime.now();
    private LocalDateTime reviewedAt;
    
    public void setId(Long id) {
        this.id = id;
    }

    public void setStatus(ClaimStatus status) {
        this.status = status;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

	public Long getId() {
		return id;
	}
	

	public Policy getPolicy() {
		return policy;
	}

	public User getReviewedBy() {
		return reviewedBy;
	}

	public BigDecimal getClaimAmount() {
		return claimAmount;
	}

	public String getReason() {
		return reason;
	}

	public ClaimStatus getStatus() {
		return status;
	}

	public String getReviewNotes() {
		return reviewNotes;
	}

	public LocalDateTime getSubmittedAt() {
		return submittedAt;
	}

	public LocalDateTime getReviewedAt() {
		return reviewedAt;
	}
	public void setPolicy(Policy policy) {
	    this.policy = policy;
	}

	public void setReviewedBy(User reviewedBy) {
	    this.reviewedBy = reviewedBy;
	}

	public void setClaimAmount(BigDecimal claimAmount) {
	    this.claimAmount = claimAmount;
	}

	public void setReason(String reason) {
	    this.reason = reason;
	}

	public void setReviewNotes(String reviewNotes) {
	    this.reviewNotes = reviewNotes;
	}

	public void setReviewedAt(LocalDateTime reviewedAt) {
	    this.reviewedAt = reviewedAt;
	}
    
}