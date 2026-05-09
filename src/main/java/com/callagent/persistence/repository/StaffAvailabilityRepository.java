package com.callagent.persistence.repository;

import com.callagent.persistence.entity.StaffAvailabilityEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDateTime;
import java.util.List;

public interface StaffAvailabilityRepository extends JpaRepository<StaffAvailabilityEntity, String> {
    List<StaffAvailabilityEntity> findByStaffIdAndAvailableDateBetween(String staffId, LocalDateTime start, LocalDateTime end);

    List<StaffAvailabilityEntity> findByStaffIdAndAvailableDateBetweenAndStartTime(String staffId, LocalDateTime start, LocalDateTime end, String startTime);

    @Modifying
    @Query("UPDATE StaffAvailabilityEntity a SET a.isBooked = :booked WHERE a.staffId = :staffId AND a.availableDate BETWEEN :start AND :end AND a.startTime = :startTime")
    int updateBookedStatus(String staffId, LocalDateTime start, LocalDateTime end, String startTime, boolean booked);
}
