package com.callagent.ai;

import com.callagent.persistence.entity.CallActionEntity;
import com.callagent.persistence.entity.CallSessionEntity;
import com.callagent.persistence.repository.CallActionRepository;
import com.callagent.persistence.repository.CallSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ActionService {

    private final CallActionRepository callActionRepo;
    private final CallSessionRepository callSessionRepo;

    public Map<String, Object> executeToolCall(String callId, String toolName, Map<String, Object> args) {
        Map<String, Object> responseJson = new HashMap<>();
        boolean success = true;
        log.info("Executing tool: {} with args: {}", toolName, args);

        try {
            switch (toolName) {
                case "create_ticket" -> responseJson = Map.of("id", "TKT-" + new Random().nextInt(10000), "status", "open");
                case "check_order_status" -> responseJson = Map.of("orderId", args.getOrDefault("orderId", ""), "status", "processing", "expectedDelivery", "tomorrow");
                case "book_appointment" -> responseJson = Map.of("appointmentId", "APT-" + System.currentTimeMillis(), "confirmed", true);
                case "reschedule_appointment" -> responseJson = Map.of("appointmentId", args.getOrDefault("appointmentId", ""), "newDate", args.getOrDefault("newDate", ""), "confirmed", true);
                case "escalateCall" -> responseJson = Map.of("status", "escalated", "humanAvailableIn", "2 minutes");
                case "send_sms" -> responseJson = Map.of("status", "sent", "to", args.getOrDefault("phoneNumber", ""));
                default -> { success = false; responseJson = Map.of("error", "Unknown tool"); }
            }
        } catch (Exception e) {
            success = false;
            responseJson = Map.of("error", e.getMessage());
        }

        try {
            Optional<CallSessionEntity> call = callSessionRepo.findById(callId);
            if (call.isPresent()) {
                CallActionEntity action = CallActionEntity.builder()
                        .call(call.get()).actionName(toolName)
                        .requestJson(args != null ? args : Map.of())
                        .responseJson(responseJson).success(success).build();
                callActionRepo.save(action);
            }
        } catch (Exception e) {
            log.warn("Action {} executed but could not save to DB: {}", toolName, e.getMessage());
        }
        return responseJson;
    }
}
