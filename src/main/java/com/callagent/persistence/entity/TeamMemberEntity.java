package com.callagent.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;
import java.time.LocalDateTime;

@Entity @Table(name = "team_members", indexes = {@Index(name = "idx_team_member_email", columnList = "email"), @Index(name = "idx_team_member_status", columnList = "status")})
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TeamMemberEntity {
    @Id @UuidGenerator @Column(length = 36) private String id;
    @Column(nullable = false) private String name;
    @Column(nullable = false, unique = true) private String email;
    @Column(nullable = false) private String password;
    @Column(nullable = false, length = 50) @Builder.Default private String role = "viewer";
    @Column(nullable = false, length = 50) @Builder.Default private String status = "pending";
    @Column(name = "last_active", nullable = false) private LocalDateTime lastActive;
    @Column(name = "agents_assigned", nullable = false) @Builder.Default private Integer agentsAssigned = 0;
    @Column(name = "campaigns_managed", nullable = false) @Builder.Default private Integer campaignsManaged = 0;
    @Column(name = "joined_at", nullable = false) private LocalDateTime joinedAt;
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

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public LocalDateTime getLastActive() {
		return lastActive;
	}

	public void setLastActive(LocalDateTime lastActive) {
		this.lastActive = lastActive;
	}

	public Integer getAgentsAssigned() {
		return agentsAssigned;
	}

	public void setAgentsAssigned(Integer agentsAssigned) {
		this.agentsAssigned = agentsAssigned;
	}

	public Integer getCampaignsManaged() {
		return campaignsManaged;
	}

	public void setCampaignsManaged(Integer campaignsManaged) {
		this.campaignsManaged = campaignsManaged;
	}

	public LocalDateTime getJoinedAt() {
		return joinedAt;
	}

	public void setJoinedAt(LocalDateTime joinedAt) {
		this.joinedAt = joinedAt;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	@PrePersist protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (lastActive == null) lastActive = LocalDateTime.now();
        if (joinedAt == null) joinedAt = LocalDateTime.now();
    }
}
