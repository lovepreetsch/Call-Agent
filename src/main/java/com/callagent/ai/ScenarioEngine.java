package com.callagent.ai;

import com.callagent.cache.CallSessionCacheService;
import com.callagent.cache.CallSessionData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ScenarioEngine {

    private final CallSessionCacheService sessionCache;

    public String detectScenario(String text) {
        String txt = text.toLowerCase();
        if (txt.contains("order") || txt.contains("status")) return "order_status";
        if (txt.contains("appoint") || txt.contains("book")) return "appointment_booking";
        if (txt.contains("reschedule") || txt.contains("change time")) return "appointment_reschedule";
        if (txt.contains("complain") || txt.contains("manager")) return "complaint_intake";
        if (txt.contains("human") || txt.contains("agent") || txt.contains("person") || txt.contains("operator")) return "escalation";
        return "general_faq";
    }

    public void evaluate(CallSessionData session, String userText) {
        String newScenario = detectScenario(userText);
        if (!"general_faq".equals(newScenario) && !newScenario.equals(session.getCurrentScenario())) {
            session.setCurrentScenario(newScenario);
            log.info("Scenario updated to [{}]", newScenario);
            sessionCache.updateSession(session);
        }
    }

    public void updateScenario(String callSid, String text) {
        CallSessionData session = sessionCache.getSession(callSid);
        if (session == null) return;
        String newScenario = detectScenario(text);
        if (!"general_faq".equals(newScenario) && !newScenario.equals(session.getCurrentScenario())) {
            session.setCurrentScenario(newScenario);
            sessionCache.updateSession(session);
            log.info("Scenario dynamically updated to [{}] for call {}", newScenario, callSid);
        }
    }
}
