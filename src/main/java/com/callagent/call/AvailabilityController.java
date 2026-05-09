package com.callagent.call;

import com.callagent.persistence.entity.*;
import com.callagent.persistence.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/availability")
@RequiredArgsConstructor
public class AvailabilityController {

    private final StaffAvailabilityRepository availabilityRepo;
    private final StaffRepository staffRepo;
    private final ServiceRepository serviceRepo;
    private final AppointmentRepository appointmentRepo;

    @GetMapping
    public ResponseEntity<?> getAvailability(@RequestParam(required = false) String serviceId,
                                              @RequestParam String date,
                                              @RequestParam(required = false) String appointmentId,
                                              @RequestParam(required = false) String time) {
        // If appointmentId is provided, resolve serviceId from it
        String resolvedServiceId = serviceId;
        if (appointmentId != null) {
            Optional<AppointmentEntity> appt = appointmentRepo.findById(appointmentId);
            if (appt.isPresent()) resolvedServiceId = appt.get().getServiceId();
        }
        if (resolvedServiceId == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "serviceId (or appointmentId) and date are required"));
        }

        // Find service to get specialization and duration
        Optional<ServiceEntity> serviceOpt = serviceRepo.findById(resolvedServiceId);
        if (serviceOpt.isEmpty()) return ResponseEntity.ok(Collections.emptyList());

        ServiceEntity service = serviceOpt.get();
        // Find all staff for this specialization
        List<StaffEntity> staffList = staffRepo.findBySpecializationId(service.getSpecializationId());

        LocalDate targetDate = LocalDate.parse(date);
        LocalDateTime dayStart = targetDate.atStartOfDay();
        LocalDateTime dayEnd = targetDate.atTime(LocalTime.MAX);

        List<Map<String, Object>> availableSlots = new ArrayList<>();
        for (StaffEntity staff : staffList) {
            List<StaffAvailabilityEntity> slots;
            if (time != null) {
                slots = availabilityRepo.findByStaffIdAndAvailableDateBetweenAndStartTime(staff.getId(), dayStart, dayEnd, time);
            } else {
                slots = availabilityRepo.findByStaffIdAndAvailableDateBetween(staff.getId(), dayStart, dayEnd);
            }
            for (StaffAvailabilityEntity slot : slots) {
                if (!slot.getIsBooked()) {
                    availableSlots.add(Map.of(
                            "staffId", staff.getId(), "staffName", staff.getName(),
                            "startTime", slot.getStartTime(), "endTime", slot.getEndTime(),
                            "availabilityId", slot.getId()));
                }
            }
        }
        return ResponseEntity.ok(availableSlots);
    }

    @PostMapping
    public ResponseEntity<StaffAvailabilityEntity> create(@RequestBody StaffAvailabilityEntity availability) {
        return ResponseEntity.status(201).body(availabilityRepo.save(availability));
    }
}
