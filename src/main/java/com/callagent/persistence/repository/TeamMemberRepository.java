package com.callagent.persistence.repository;

import com.callagent.persistence.entity.TeamMemberEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TeamMemberRepository extends JpaRepository<TeamMemberEntity, String> {
    Optional<TeamMemberEntity> findByEmail(String email);
}
