package com.callagent.persistence.repository;

import com.callagent.persistence.entity.SpecializationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpecializationRepository extends JpaRepository<SpecializationEntity, String> {
}
