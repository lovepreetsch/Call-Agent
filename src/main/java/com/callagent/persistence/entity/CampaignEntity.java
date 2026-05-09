package com.callagent.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;
import java.time.LocalDateTime;

@Entity @Table(name = "campaigns", indexes = {@Index(name = "idx_campaign_status", columnList = "status"), @Index(name = "idx_campaign_created_at", columnList = "created_at")})
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CampaignEntity {
    @Id @UuidGenerator @Column(length = 36) private String id;
    @Column(nullable = false) private String name;
    @Column(nullable = false, length = 50) @Builder.Default private String status = "draft";
    @Column(nullable = false, length = 50) @Builder.Default private String type = "outbound_sales";
    @Column(name = "total_contacts", nullable = false) @Builder.Default private Integer totalContacts = 0;
    @Column(name = "contacts_called", nullable = false) @Builder.Default private Integer contactsCalled = 0;
    @Column(name = "successful_calls", nullable = false) @Builder.Default private Integer successfulCalls = 0;
    @Column(name = "conversion_rate", nullable = false) @Builder.Default private Integer conversionRate = 0;
    @Column(name = "agent_assigned", nullable = false) @Builder.Default private String agentAssigned = "";
    @Column(name = "start_date", nullable = false) private LocalDateTime startDate;
    @Column(name = "end_date") private LocalDateTime endDate;
    @Column(name = "daily_target", nullable = false) @Builder.Default private Integer dailyTarget = 0;
    @Column(name = "estimated_completion", nullable = false) private LocalDateTime estimatedCompletion;
    @Column(name = "created_at", nullable = false) private LocalDateTime createdAt;
    
    public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public Integer getTotalContacts() {
		return totalContacts;
	}

	public void setTotalContacts(Integer totalContacts) {
		this.totalContacts = totalContacts;
	}

	public Integer getContactsCalled() {
		return contactsCalled;
	}

	public void setContactsCalled(Integer contactsCalled) {
		this.contactsCalled = contactsCalled;
	}

	public Integer getSuccessfulCalls() {
		return successfulCalls;
	}

	public void setSuccessfulCalls(Integer successfulCalls) {
		this.successfulCalls = successfulCalls;
	}

	public Integer getConversionRate() {
		return conversionRate;
	}

	public void setConversionRate(Integer conversionRate) {
		this.conversionRate = conversionRate;
	}

	public String getAgentAssigned() {
		return agentAssigned;
	}

	public void setAgentAssigned(String agentAssigned) {
		this.agentAssigned = agentAssigned;
	}

	public LocalDateTime getStartDate() {
		return startDate;
	}

	public void setStartDate(LocalDateTime startDate) {
		this.startDate = startDate;
	}

	public LocalDateTime getEndDate() {
		return endDate;
	}

	public void setEndDate(LocalDateTime endDate) {
		this.endDate = endDate;
	}

	public Integer getDailyTarget() {
		return dailyTarget;
	}

	public void setDailyTarget(Integer dailyTarget) {
		this.dailyTarget = dailyTarget;
	}

	public LocalDateTime getEstimatedCompletion() {
		return estimatedCompletion;
	}

	public void setEstimatedCompletion(LocalDateTime estimatedCompletion) {
		this.estimatedCompletion = estimatedCompletion;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	@PrePersist protected void onCreate() { if (createdAt == null) createdAt = LocalDateTime.now(); }
}
