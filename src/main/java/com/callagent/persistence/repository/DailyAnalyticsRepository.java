package com.callagent.persistence.repository;

import com.callagent.persistence.entity.DailyAnalyticsEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DailyAnalyticsRepository extends JpaRepository<DailyAnalyticsEntity, String> {
    Optional<DailyAnalyticsEntity> findByDate(String date);
}
