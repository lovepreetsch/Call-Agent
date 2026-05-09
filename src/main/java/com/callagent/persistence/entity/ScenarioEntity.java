package com.callagent.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;
import java.time.LocalDateTime;
import java.util.List;

@Entity @Table(name = "scenarios", indexes = {@Index(name = "idx_scenario_status", columnList = "status")})
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ScenarioEntity {
    @Id @UuidGenerator @Column(length = 36) private String id;
    @Column(nullable = false) private String name;
    @Column(nullable = false, columnDefinition = "TEXT") private String description;
    @JdbcTypeCode(SqlTypes.JSON) @Column(name = "trigger_keywords", nullable = false, columnDefinition = "JSON") private List<String> triggerKeywords;
    @Column(nullable = false, length = 500) private String action;
    @Column(nullable = false, length = 50) @Builder.Default private String status = "active";
    @Column(name = "success_rate", nullable = false) @Builder.Default private Integer successRate = 0;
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


	public String getDescription() {
		return description;
	}


	public void setDescription(String description) {
		this.description = description;
	}


	public List<String> getTriggerKeywords() {
		return triggerKeywords;
	}


	public void setTriggerKeywords(List<String> triggerKeywords) {
		this.triggerKeywords = triggerKeywords;
	}


	public String getAction() {
		return action;
	}


	public void setAction(String action) {
		this.action = action;
	}


	public String getStatus() {
		return status;
	}


	public void setStatus(String status) {
		this.status = status;
	}


	public Integer getSuccessRate() {
		return successRate;
	}


	public void setSuccessRate(Integer successRate) {
		this.successRate = successRate;
	}


	public LocalDateTime getCreatedAt() {
		return createdAt;
	}


	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}


	@PrePersist protected void onCreate() { if (createdAt == null) createdAt = LocalDateTime.now(); }
}
