package com.ingescompany.doofplus.platform.monitoring.infrastructure.persistence.jpa.assemblers;

import com.ingescompany.doofplus.platform.monitoring.domain.model.entities.EquipmentCalibration;
import com.ingescompany.doofplus.platform.monitoring.infrastructure.persistence.jpa.entities.EquipmentCalibrationPersistenceEntity;

public final class EquipmentCalibrationPersistenceAssembler {

    private EquipmentCalibrationPersistenceAssembler() {
    }

    public static EquipmentCalibration toDomainFromPersistence(EquipmentCalibrationPersistenceEntity entity) {
        if (entity == null) return null;
        return new EquipmentCalibration(
                entity.getId(),
                entity.getEquipmentId(),
                entity.getCalibrationDate(),
                entity.getCertificate(),
                entity.getPerformedBy(),
                entity.getCalibrationDue()
        );
    }

    public static EquipmentCalibrationPersistenceEntity toPersistenceFromDomain(EquipmentCalibration domain) {
        if (domain == null) return null;
        var entity = new EquipmentCalibrationPersistenceEntity();
        entity.setId(domain.id());
        entity.setEquipmentId(domain.equipmentId());
        entity.setCalibrationDate(domain.calibrationDate());
        entity.setCertificate(domain.certificate());
        entity.setPerformedBy(domain.performedBy());
        entity.setCalibrationDue(domain.calibrationDue());
        return entity;
    }
}
