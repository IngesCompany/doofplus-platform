package com.ingescompany.doofplus.platform.monitoring.interfaces.rest.resources;

import java.time.LocalDate;

public record CalibrationResource(
        Long id,
        Long equipmentId,
        LocalDate calibrationDate,
        String certificate,
        String performedBy,
        LocalDate calibrationDue
) {
}
