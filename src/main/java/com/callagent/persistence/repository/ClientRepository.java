package com.callagent.persistence.repository;

import com.callagent.persistence.entity.ClientEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<ClientEntity, String> {
    Optional<ClientEntity> findByPhone(String phone);
    Optional<ClientEntity> findByEmail(String email);
}
