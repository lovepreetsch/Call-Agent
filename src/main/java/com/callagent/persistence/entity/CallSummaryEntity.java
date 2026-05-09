package com.callagent.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "call_summary")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CallSummaryEntity {

    @Id
    @Column(name = "call_id", length = 36)
    private String callId;

    @Column(name = "short_summary", nullable = false, columnDefinition = "TEXT")
    private String shortSummary;

    @Column(length = 50)
    private String sentiment;

    @Column(name = "followup_required", nullable = false)
    @Builder.Default
    private Boolean followupRequired = false;

    @Column(name = "followup_reason", columnDefinition = "TEXT")
    private String followupReason;

    @Column(length = 20)
    private String priority;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "call_id")
    @MapsId
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private CallSessionEntity call;

	public String getCallId() {
		return callId;
	}

	public void setCallId(String callId) {
		this.callId = callId;
	}

	public String getShortSummary() {
		return shortSummary;
	}

	public void setShortSummary(String shortSummary) {
		this.shortSummary = shortSummary;
	}

	public String getSentiment() {
		return sentiment;
	}

	public void setSentiment(String sentiment) {
		this.sentiment = sentiment;
	}

	public Boolean getFollowupRequired() {
		return followupRequired;
	}

	public void setFollowupRequired(Boolean followupRequired) {
		this.followupRequired = followupRequired;
	}

	public String getFollowupReason() {
		return followupReason;
	}

	public void setFollowupReason(String followupReason) {
		this.followupReason = followupReason;
	}

	public String getPriority() {
		return priority;
	}

	public void setPriority(String priority) {
		this.priority = priority;
	}

	public CallSessionEntity getCall() {
		return call;
	}

	public void setCall(CallSessionEntity call) {
		this.call = call;
	}
    
    
}
