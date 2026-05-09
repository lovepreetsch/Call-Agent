package com.callagent.persistence.repository;

import com.callagent.persistence.entity.AppointmentEntity;
import com.callagent.persistence.entity.AppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<AppointmentEntity, String> {
    Page<AppointmentEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);
    List<AppointmentEntity> findBySessionIdAndStatusNot(String sessionId, AppointmentStatus status);
    List<AppointmentEntity> findByClientIdAndStatusNot(String clientId, AppointmentStatus status);
}
