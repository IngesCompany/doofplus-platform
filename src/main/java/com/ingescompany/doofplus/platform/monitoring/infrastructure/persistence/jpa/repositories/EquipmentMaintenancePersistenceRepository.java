package com.ingescompany.doofplus.platform.monitoring.infrastructure.persistence.jpa.repositories;

import com.ingescompany.doofplus.platform.monitoring.infrastructure.persistence.jpa.entities.EquipmentMaintenancePersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EquipmentMaintenancePersistenceRepository extends JpaRepository<EquipmentMaintenancePersistenceEntity, Long> {
    List<EquipmentMaintenancePersistenceEntity> findAllByEquipmentIdOrderByMaintenanceDateDesc(Long equipmentId);
}
