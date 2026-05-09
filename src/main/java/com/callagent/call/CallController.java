package com.callagent.call;

import com.callagent.persistence.entity.*;
import com.callagent.persistence.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
public class CallController {

    private final DashboardCallRepository dashboardCallRepo;
    private final DailyAnalyticsRepository analyticsRepo;
    private final ScenarioRepository scenarioRepo;
    private final VoiceAgentRepository voiceAgentRepo;

    // ── Dashboard Calls ──
    @GetMapping("/api/calls")
    public List<DashboardCallEntity> getCalls() {
        return dashboardCallRepo.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    @GetMapping("/api/calls/recent")
    public List<DashboardCallEntity> getRecentCalls(@RequestParam(defaultValue = "10") int limit) {
        return dashboardCallRepo.findAllByOrderByCreatedAtDesc(PageRequest.of(0, limit)).getContent();
    }

    @PostMapping("/api/calls")
    public ResponseEntity<DashboardCallEntity> createCall(@RequestBody DashboardCallEntity call) {
        return ResponseEntity.status(201).body(dashboardCallRepo.save(call));
    }

    @GetMapping("/api/export/calls")
    public ResponseEntity<?> exportCalls(@RequestParam(required = false) String startDate,
                                         @RequestParam(required = false) String endDate,
                                         @RequestParam(defaultValue = "json") String format) {
        List<DashboardCallEntity> calls;
        if (startDate != null && endDate != null) {
            LocalDateTime start = LocalDate.parse(startDate).atStartOfDay();
            LocalDateTime end = LocalDate.parse(endDate).atTime(LocalTime.MAX);
            calls = dashboardCallRepo.findByCreatedAtBetweenOrderByCreatedAtDesc(start, end);
        } else {
            calls = dashboardCallRepo.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        }
        if ("csv".equals(format)) {
            StringBuilder csv = new StringBuilder("Date,Customer Name,Inquiry Type,Duration,Status\n");
            for (DashboardCallEntity c : calls) {
                csv.append(String.format("%s,%s,\"%s\",%d,%s\n",
                        c.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE), c.getCustomerName(),
                        c.getInquiryType(), c.getDuration(), c.getStatus()));
            }
            return ResponseEntity.ok().header("Content-Type", "text/csv")
                    .header("Content-Disposition", "attachment; filename=call-logs.csv").body(csv.toString());
        }
        return ResponseEntity.ok(calls);
    }

    // ── Dashboard Stats ──
    @GetMapping("/api/dashboard/stats")
    public Map<String, Object> getDashboardStats() {
        long totalCalls = dashboardCallRepo.count();
        long activeScenarios = scenarioRepo.countByStatus("active");
        long voiceAgents = voiceAgentRepo.count();
        return Map.of("totalCalls", totalCalls, "activeScenarios", activeScenarios,
                "voiceAgents", voiceAgents, "successRate", 85);
    }

    // ── Analytics ──
    @GetMapping("/api/analytics")
    public List<DailyAnalyticsEntity> getAnalytics() {
        return analyticsRepo.findAll(Sort.by(Sort.Direction.DESC, "date"));
    }

    // ── Session ──
    @PostMapping("/api/call/session")
    public Map<String, String> createSession() {
        return Map.of("sessionId", UUID.randomUUID().toString());
    }
}
