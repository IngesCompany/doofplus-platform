package com.ingescompany.doofplus.platform.monitoring.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record RecordCalibrationResource(
        @Schema(example = "2026-11-20") @NotNull(message = "{monitoring.calibration.error.date.notNull}")
        LocalDate calibrationDate,
        @Schema(example = "CAL-2026-118.pdf") @NotBlank(message = "{monitoring.calibration.error.certificate.notBlank}")
        String certificate,
        @Schema(example = "Metrología Andina S.A.C.") @NotBlank(message = "{monitoring.calibration.error.performedBy.notBlank}")
        String performedBy,
        @Schema(example = "2027-05-20") @NotNull(message = "{monitoring.calibration.error.due.notNull}")
        LocalDate calibrationDue
) {
}
