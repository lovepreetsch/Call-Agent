package com.callagent.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;
import java.time.LocalDateTime;

@Entity @Table(name = "voice_agents", indexes = {@Index(name = "idx_voice_agent_status", columnList = "status")})
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class VoiceAgentEntity {
    @Id @UuidGenerator @Column(length = 36) private String id;
    @Column(nullable = false) private String name;
    @Column(nullable = false, length = 50) @Builder.Default private String status = "active";
    @Column(nullable = false, length = 50) @Builder.Default private String type = "inbound";
    @Column(name = "calls_handled", nullable = false) @Builder.Default private Integer callsHandled = 0;
    @Column(name = "success_rate", nullable = false) @Builder.Default private Integer successRate = 0;
    @Column(name = "avg_call_duration", nullable = false, length = 50) @Builder.Default private String avgCallDuration = "0m 0s";
    @Column(name = "voice_model", nullable = false, length = 100) @Builder.Default private String voiceModel = "Default";
    @Column(name = "is_live", nullable = false) @Builder.Default private Boolean isLive = false;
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


	public Integer getCallsHandled() {
		return callsHandled;
	}


	public void setCallsHandled(Integer callsHandled) {
		this.callsHandled = callsHandled;
	}


	public Integer getSuccessRate() {
		return successRate;
	}


	public void setSuccessRate(Integer successRate) {
		this.successRate = successRate;
	}


	public String getAvgCallDuration() {
		return avgCallDuration;
	}


	public void setAvgCallDuration(String avgCallDuration) {
		this.avgCallDuration = avgCallDuration;
	}


	public String getVoiceModel() {
		return voiceModel;
	}


	public void setVoiceModel(String voiceModel) {
		this.voiceModel = voiceModel;
	}


	public Boolean getIsLive() {
		return isLive;
	}


	public void setIsLive(Boolean isLive) {
		this.isLive = isLive;
	}


	public LocalDateTime getCreatedAt() {
		return createdAt;
	}


	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}


	@PrePersist protected void onCreate() { if (createdAt == null) createdAt = LocalDateTime.now(); }
}
