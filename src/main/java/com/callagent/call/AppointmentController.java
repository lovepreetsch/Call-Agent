package com.callagent.call;

import com.callagent.persistence.entity.*;
import com.callagent.persistence.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
@Slf4j
public class AppointmentController {

    private final AppointmentRepository appointmentRepo;
    private final ServiceRepository serviceRepo;

    @GetMapping
    public List<AppointmentEntity> getAppointments(@RequestParam(required = false) String sessionId,
                                                    @RequestParam(required = false) String clientId) {
        if (sessionId != null) return appointmentRepo.findBySessionIdAndStatusNot(sessionId, AppointmentStatus.CANCELLED);
        if (clientId != null) return appointmentRepo.findByClientIdAndStatusNot(clientId, AppointmentStatus.CANCELLED);
        return appointmentRepo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppointmentEntity> getById(@PathVariable String id) {
        return appointmentRepo.findById(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body) {
        String serviceId = (String) body.get("serviceId");
        String staffId = (String) body.get("staffId");
        String date = (String) body.get("date");
        String time = (String) body.get("time");
        String endTime = (String) body.getOrDefault("endTime", time);
        String clientId = (String) body.get("clientId");
        if (serviceId == null || staffId == null || date == null || time == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Missing required fields"));
        }
        if (clientId == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "clientId is required"));
        }
        AppointmentEntity appt = AppointmentEntity.builder()
                .clientName("Voice Client").sessionId(UUID.randomUUID().toString())
                .serviceId(serviceId).staffId(staffId)
                .appointmentDate(LocalDate.parse(date).atStartOfDay())
                .startTime(time).endTime(endTime).status(AppointmentStatus.BOOKED).clientId(clientId).build();
        return ResponseEntity.status(201).body(appointmentRepo.save(appt));
    }

    @PutMapping("/reschedule/{id}")
    public ResponseEntity<?> reschedule(@PathVariable String id, @RequestBody Map<String, Object> body) {
        log.info("Incoming reschedule request for {}: {}", id, body);
        return appointmentRepo.findById(id).map(appt -> {
            appt.setAppointmentDate(LocalDate.parse((String) body.get("date")).atStartOfDay());
            appt.setStartTime((String) body.get("startTime"));
            appt.setEndTime((String) body.get("endTime"));
            if (body.get("staffId") != null) appt.setStaffId((String) body.get("staffId"));
            appt.setStatus(AppointmentStatus.RESCHEDULED);
            return ResponseEntity.ok(appointmentRepo.save(appt));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/cancel/{id}")
    public ResponseEntity<?> cancel(@PathVariable String id, @RequestBody(required = false) Map<String, String> body) {
        return appointmentRepo.findById(id).map(appt -> {
            appt.setStatus(AppointmentStatus.CANCELLED);
            appt.setCancelReason(body != null ? body.getOrDefault("reason", "User requested via voice") : "User requested via voice");
            appointmentRepo.save(appt);
            return ResponseEntity.ok(Map.of("message", "Appointment cancelled"));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id, @RequestBody(required = false) Map<String, String> body) {
        return cancel(id, body);
    }
}
