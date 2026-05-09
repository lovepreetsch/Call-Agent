package com.callagent.gemini;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Data
public class ConversationData {
    private String sessionId;
    private String clientName;
    private String clientId;
    private String specializationId;
    private String serviceId;
    private String staffId;
    private String appointmentDate;
    private String startTime;
    private String appointmentId;
    private String suggestedAppointmentId;
    private Integer serviceDuration;
    private String collectedFirstName;
    private String collectedLastName;
    private String collectedPhone;
    private String collectedEmail;
    private List<Map<String, Object>> availableSlots;
    private Map<String, Object> pendingService;
    private Map<String, Object> singleAvailableSlot;
}
