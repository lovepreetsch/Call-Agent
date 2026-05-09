package com.callagent.persistence.repository;

import com.callagent.persistence.entity.ServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ServiceRepository extends JpaRepository<ServiceEntity, String> {
    List<ServiceEntity> findBySpecializationId(String specializationId);
}
