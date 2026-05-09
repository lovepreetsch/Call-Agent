package com.callagent.persistence.repository;

import com.callagent.persistence.entity.CallSessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CallSessionRepository extends JpaRepository<CallSessionEntity, String> {
    Optional<CallSessionEntity> findByCallSid(String callSid);
}
