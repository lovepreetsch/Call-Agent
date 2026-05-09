package com.callagent.persistence.repository;

import com.callagent.persistence.entity.CallActionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CallActionRepository extends JpaRepository<CallActionEntity, String> {
    List<CallActionEntity> findByCallId(String callId);
}
