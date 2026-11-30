package com.ingescompany.doofplus.platform.monitoring.infrastructure.persistence.jpa.adapters;

import com.ingescompany.doofplus.platform.monitoring.domain.model.entities.EquipmentCalibration;
import com.ingescompany.doofplus.platform.monitoring.domain.repositories.EquipmentCalibrationRepository;
import com.ingescompany.doofplus.platform.monitoring.infrastructure.persistence.jpa.assemblers.EquipmentCalibrationPersistenceAssembler;
import com.ingescompany.doofplus.platform.monitoring.infrastructure.persistence.jpa.repositories.EquipmentCalibrationPersistenceRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class EquipmentCalibrationRepositoryImpl implements EquipmentCalibrationRepository {

    private final EquipmentCalibrationPersistenceRepository persistenceRepository;

    public EquipmentCalibrationRepositoryImpl(EquipmentCalibrationPersistenceRepository persistenceRepository) {
        this.persistenceRepository = persistenceRepository;
    }

    @Override
    public EquipmentCalibration save(EquipmentCalibration calibration) {
        var entity = EquipmentCalibrationPersistenceAssembler.toPersistenceFromDomain(calibration);
        return EquipmentCalibrationPersistenceAssembler.toDomainFromPersistence(persistenceRepository.save(entity));
    }

    @Override
    public List<EquipmentCalibration> findAllByEquipmentId(Long equipmentId) {
        return persistenceRepository.findAllByEquipmentIdOrderByCalibrationDateDesc(equipmentId).stream()
                .map(EquipmentCalibrationPersistenceAssembler::toDomainFromPersistence)
                .toList();
    }
}
