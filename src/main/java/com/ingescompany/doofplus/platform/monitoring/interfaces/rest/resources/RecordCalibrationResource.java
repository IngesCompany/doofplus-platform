package com.ingescompany.doofplus.platform.monitoring.interfaces.rest.resources;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record RecordCalibrationResource(
        @NotNull(message = "{monitoring.calibration.error.date.notNull}")
        LocalDate calibrationDate,
        @NotBlank(message = "{monitoring.calibration.error.certificate.notBlank}")
        String certificate,
        @NotBlank(message = "{monitoring.calibration.error.performedBy.notBlank}")
        String performedBy,
        @NotNull(message = "{monitoring.calibration.error.due.notNull}")
        LocalDate calibrationDue
) {
}
