package com.ingescompany.doofplus.platform.monitoring.interfaces.rest.transform;

import com.ingescompany.doofplus.platform.monitoring.domain.model.commands.RecordCalibrationCommand;
import com.ingescompany.doofplus.platform.monitoring.interfaces.rest.resources.RecordCalibrationResource;

public final class RecordCalibrationCommandFromResourceAssembler {

    private RecordCalibrationCommandFromResourceAssembler() {
    }

    public static RecordCalibrationCommand toCommandFromResource(Long equipmentId, RecordCalibrationResource resource) {
        if (resource == null) return null;
        return new RecordCalibrationCommand(
                equipmentId,
                resource.calibrationDate(),
                resource.certificate(),
                resource.performedBy(),
                resource.calibrationDue()
        );
    }
}
