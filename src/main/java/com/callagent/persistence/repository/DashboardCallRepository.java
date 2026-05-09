package com.callagent.persistence.repository;

import com.callagent.persistence.entity.DashboardCallEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface DashboardCallRepository extends JpaRepository<DashboardCallEntity, String> {
    Page<DashboardCallEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);
    List<DashboardCallEntity> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime start, LocalDateTime end);
}
