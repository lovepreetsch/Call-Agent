package com.callagent.persistence.repository;

import com.callagent.persistence.entity.CallSummaryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CallSummaryRepository extends JpaRepository<CallSummaryEntity, String> {
}
