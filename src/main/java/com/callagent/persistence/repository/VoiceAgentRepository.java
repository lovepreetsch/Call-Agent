package com.callagent.persistence.repository;

import com.callagent.persistence.entity.VoiceAgentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VoiceAgentRepository extends JpaRepository<VoiceAgentEntity, String> {
}
