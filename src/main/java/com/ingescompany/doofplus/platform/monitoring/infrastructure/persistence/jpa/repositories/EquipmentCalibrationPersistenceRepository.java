package com.ingescompany.doofplus.platform.monitoring.infrastructure.persistence.jpa.repositories;

import com.ingescompany.doofplus.platform.monitoring.infrastructure.persistence.jpa.entities.EquipmentCalibrationPersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EquipmentCalibrationPersistenceRepository extends JpaRepository<EquipmentCalibrationPersistenceEntity, Long> {
    List<EquipmentCalibrationPersistenceEntity> findAllByEquipmentIdOrderByCalibrationDateDesc(Long equipmentId);
}
