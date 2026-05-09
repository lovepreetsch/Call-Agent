package com.callagent.persistence.repository;

import com.callagent.persistence.entity.CallTranscriptSegmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CallTranscriptSegmentRepository extends JpaRepository<CallTranscriptSegmentEntity, String> {
    List<CallTranscriptSegmentEntity> findByCallIdOrderByCreatedAtAsc(String callId);
}
