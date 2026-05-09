package com.callagent.persistence.repository;

import com.callagent.persistence.entity.ScenarioEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScenarioRepository extends JpaRepository<ScenarioEntity, String> {
    long countByStatus(String status);
}
