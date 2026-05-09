package com.callagent.jobs;

import com.callagent.persistence.entity.CallSessionEntity;
import com.callagent.persistence.repository.CallSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DailyLogbookJob {

    private final CallSessionRepository callSessionRepo;

    @Scheduled(cron = "0 4 18 * * *")
    public void generateDailySummary() {
        log.info("Running Daily Logbook Job...");
        LocalDateTime today = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        List<CallSessionEntity> calls = callSessionRepo.findAll().stream()
                .filter(c -> c.getStartedAt() != null && c.getStartedAt().isAfter(today))
                .toList();

        long total = calls.size();
        long resolved = calls.stream().filter(c -> Boolean.TRUE.equals(c.getResolved())).count();
        long escalated = calls.stream().filter(c -> Boolean.TRUE.equals(c.getEscalated())).count();

        log.info("=== Daily Logbook Summary ===");
        log.info("Total Calls: {}", total);
        log.info("Resolved: {}", resolved);
        log.info("Escalated: {}", escalated);
        log.info("=============================");
    }
}
