package com.callagent.persistence.repository;

import com.callagent.persistence.entity.StaffEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StaffRepository extends JpaRepository<StaffEntity, String> {
    Optional<StaffEntity> findByEmail(String email);
    List<StaffEntity> findBySpecializationId(String specializationId);
}
