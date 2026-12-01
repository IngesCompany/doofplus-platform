package com.ingescompany.doofplus.platform.monitoring.interfaces.rest.transform;

import com.ingescompany.doofplus.platform.monitoring.domain.model.entities.EquipmentCalibration;
import com.ingescompany.doofplus.platform.monitoring.interfaces.rest.resources.CalibrationResource;

public final class CalibrationResourceFromEntityAssembler {

    private CalibrationResourceFromEntityAssembler() {
    }

    public static CalibrationResource toResourceFromEntity(EquipmentCalibration entity) {
        if (entity == null) return null;
        return new CalibrationResource(
                entity.id(),
                entity.equipmentId(),
                entity.calibrationDate(),
                entity.certificate(),
                entity.performedBy(),
                entity.calibrationDue()
        );
    }
}
