package com.ingescompany.doofplus.platform.monitoring.domain.model.entities;

import java.time.LocalDate;

public record EquipmentCalibration(
        Long id,
        Long equipmentId,
        LocalDate calibrationDate,
        String certificate,
        String performedBy,
        LocalDate calibrationDue
) {
    public EquipmentCalibration {
        if (equipmentId == null) {
            throw new IllegalArgumentException("monitoring.calibration.error.equipmentId.notNull");
        }
        if (calibrationDate == null) {
            throw new IllegalArgumentException("monitoring.calibration.error.date.notNull");
        }
        if (certificate == null || certificate.isBlank()) {
            throw new IllegalArgumentException("monitoring.calibration.error.certificate.notBlank");
        }
        if (performedBy == null || performedBy.isBlank()) {
            throw new IllegalArgumentException("monitoring.calibration.error.performedBy.notBlank");
        }
        if (calibrationDue == null || !calibrationDue.isAfter(calibrationDate)) {
            throw new IllegalArgumentException("monitoring.calibration.error.due.invalid");
        }
    }
}
