package com.callagent.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;

@Entity
@Table(name = "dashboard_calls", indexes = {
        @Index(name = "idx_dashboard_call_created_at", columnList = "created_at"),
        @Index(name = "idx_dashboard_call_status", columnList = "status")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardCallEntity {

    @Id
    @UuidGenerator
    @Column(length = 36)
    private String id;

    @Column(name = "customer_name", nullable = false)
    private String customerName;

    @Column(name = "inquiry_type", nullable = false, length = 100)
    private String inquiryType;

    @Column(name = "customer_message", nullable = false, columnDefinition = "TEXT")
    private String customerMessage;

    @Column(name = "agent_response", nullable = false, columnDefinition = "TEXT")
    private String agentResponse;

    @Column(nullable = false)
    private Integer duration;

    @Column(nullable = false, length = 50)
    private String status;

    @Column(name = "matched_scenario_id", length = 36)
    private String matchedScenarioId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getCustomerName() {
		return customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public String getInquiryType() {
		return inquiryType;
	}

	public void setInquiryType(String inquiryType) {
		this.inquiryType = inquiryType;
	}

	public String getCustomerMessage() {
		return customerMessage;
	}

	public void setCustomerMessage(String customerMessage) {
		this.customerMessage = customerMessage;
	}

	public String getAgentResponse() {
		return agentResponse;
	}

	public void setAgentResponse(String agentResponse) {
		this.agentResponse = agentResponse;
	}

	public Integer getDuration() {
		return duration;
	}

	public void setDuration(Integer duration) {
		this.duration = duration;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getMatchedScenarioId() {
		return matchedScenarioId;
	}

	public void setMatchedScenarioId(String matchedScenarioId) {
		this.matchedScenarioId = matchedScenarioId;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	@PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}
