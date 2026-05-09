package com.callagent.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "calls", indexes = {
        @Index(name = "idx_calls_call_sid", columnList = "call_sid"),
        @Index(name = "idx_calls_started_at", columnList = "started_at"),
        @Index(name = "idx_calls_final_status", columnList = "final_status")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CallSessionEntity {

    @Id
    @UuidGenerator
    @Column(length = 36)
    private String id;

    @Column(name = "call_sid", nullable = false, unique = true)
    private String callSid;

    @Column(name = "phone_number", nullable = false, length = 50)
    private String phoneNumber;

    @Column(nullable = false, length = 20)
    private String direction;

    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    @Column(name = "ended_at")
    private LocalDateTime endedAt;

    private Integer duration;

    @Column(name = "final_status", length = 50)
    private String finalStatus;

    @Column(name = "final_scenario", length = 500)
    private String finalScenario;

    @Column(nullable = false)
    @Builder.Default
    private Boolean resolved = false;

    @Column(nullable = false)
    @Builder.Default
    private Boolean escalated = false;

    @OneToMany(mappedBy = "call", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CallActionEntity> actions = new ArrayList<>();

    @OneToOne(mappedBy = "call", cascade = CascadeType.ALL, orphanRemoval = true)
    private CallSummaryEntity summary;

    @OneToMany(mappedBy = "call", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CallTranscriptSegmentEntity> transcripts = new ArrayList<>();

    public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getCallSid() {
		return callSid;
	}

	public void setCallSid(String callSid) {
		this.callSid = callSid;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getDirection() {
		return direction;
	}

	public void setDirection(String direction) {
		this.direction = direction;
	}

	public LocalDateTime getStartedAt() {
		return startedAt;
	}

	public void setStartedAt(LocalDateTime startedAt) {
		this.startedAt = startedAt;
	}

	public LocalDateTime getEndedAt() {
		return endedAt;
	}

	public void setEndedAt(LocalDateTime endedAt) {
		this.endedAt = endedAt;
	}

	public Integer getDuration() {
		return duration;
	}

	public void setDuration(Integer duration) {
		this.duration = duration;
	}

	public String getFinalStatus() {
		return finalStatus;
	}

	public void setFinalStatus(String finalStatus) {
		this.finalStatus = finalStatus;
	}

	public String getFinalScenario() {
		return finalScenario;
	}

	public void setFinalScenario(String finalScenario) {
		this.finalScenario = finalScenario;
	}

	public Boolean getResolved() {
		return resolved;
	}

	public void setResolved(Boolean resolved) {
		this.resolved = resolved;
	}

	public Boolean getEscalated() {
		return escalated;
	}

	public void setEscalated(Boolean escalated) {
		this.escalated = escalated;
	}

	public List<CallActionEntity> getActions() {
		return actions;
	}

	public void setActions(List<CallActionEntity> actions) {
		this.actions = actions;
	}

	public CallSummaryEntity getSummary() {
		return summary;
	}

	public void setSummary(CallSummaryEntity summary) {
		this.summary = summary;
	}

	public List<CallTranscriptSegmentEntity> getTranscripts() {
		return transcripts;
	}

	public void setTranscripts(List<CallTranscriptSegmentEntity> transcripts) {
		this.transcripts = transcripts;
	}

	@PrePersist
    protected void onCreate() {
        if (startedAt == null) startedAt = LocalDateTime.now();
    }
}
