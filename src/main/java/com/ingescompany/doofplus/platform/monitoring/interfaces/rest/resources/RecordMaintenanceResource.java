package com.ingescompany.doofplus.platform.monitoring.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record RecordMaintenanceResource(
        @Schema(example = "2026-11-18") @NotNull(message = "{monitoring.maintenance.error.date.notNull}")
        LocalDate maintenanceDate,
        @Schema(example = "Mantenimiento de planta") @NotBlank(message = "{monitoring.maintenance.error.performedBy.notBlank}")
        String performedBy,
        @Schema(example = "WO-2026-0331") @NotBlank(message = "{monitoring.maintenance.error.workOrder.notBlank}")
        String workOrder,
        @Schema(example = "2027-02-18") @NotNull(message = "{monitoring.maintenance.error.nextMaintenance.notNull}")
        LocalDate nextMaintenance
) {
}
