package com.callagent.persistence.repository;

import com.callagent.persistence.entity.CampaignEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CampaignRepository extends JpaRepository<CampaignEntity, String> {
}
