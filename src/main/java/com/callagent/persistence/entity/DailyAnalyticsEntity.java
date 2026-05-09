package com.callagent.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;
import java.time.LocalDateTime;

@Entity
@Table(name = "daily_analytics", indexes = {
        @Index(name = "idx_analytics_date", columnList = "date")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyAnalyticsEntity {
    @Id @UuidGenerator @Column(length = 36) private String id;
    @Column(nullable = false, unique = true, length = 10) private String date;
    @Column(name = "total_calls", nullable = false) @Builder.Default private Integer totalCalls = 0;
    @Column(name = "resolved_calls", nullable = false) @Builder.Default private Integer resolvedCalls = 0;
    @Column(name = "escalated_calls", nullable = false) @Builder.Default private Integer escalatedCalls = 0;
    @Column(name = "failed_calls", nullable = false) @Builder.Default private Integer failedCalls = 0;
    @Column(name = "avg_duration", nullable = false) @Builder.Default private Integer avgDuration = 0;
    @Column(name = "created_at", nullable = false) private LocalDateTime createdAt;
    
    
    public String getId() {
		return id;
	}


	public void setId(String id) {
		this.id = id;
	}


	public String getDate() {
		return date;
	}


	public void setDate(String date) {
		this.date = date;
	}


	public Integer getTotalCalls() {
		return totalCalls;
	}


	public void setTotalCalls(Integer totalCalls) {
		this.totalCalls = totalCalls;
	}


	public Integer getResolvedCalls() {
		return resolvedCalls;
	}


	public void setResolvedCalls(Integer resolvedCalls) {
		this.resolvedCalls = resolvedCalls;
	}


	public Integer getEscalatedCalls() {
		return escalatedCalls;
	}


	public void setEscalatedCalls(Integer escalatedCalls) {
		this.escalatedCalls = escalatedCalls;
	}


	public Integer getFailedCalls() {
		return failedCalls;
	}


	public void setFailedCalls(Integer failedCalls) {
		this.failedCalls = failedCalls;
	}


	public Integer getAvgDuration() {
		return avgDuration;
	}


	public void setAvgDuration(Integer avgDuration) {
		this.avgDuration = avgDuration;
	}


	public LocalDateTime getCreatedAt() {
		return createdAt;
	}


	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}


	@PrePersist protected void onCreate() { if (createdAt == null) createdAt = LocalDateTime.now(); }
}
