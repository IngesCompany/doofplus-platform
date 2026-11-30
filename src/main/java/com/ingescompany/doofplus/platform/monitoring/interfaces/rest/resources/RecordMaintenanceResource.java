package com.ingescompany.doofplus.platform.monitoring.interfaces.rest.resources;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record RecordMaintenanceResource(
        @NotNull(message = "{monitoring.maintenance.error.date.notNull}")
        LocalDate maintenanceDate,
        @NotBlank(message = "{monitoring.maintenance.error.performedBy.notBlank}")
        String performedBy,
        @NotBlank(message = "{monitoring.maintenance.error.workOrder.notBlank}")
        String workOrder,
        @NotNull(message = "{monitoring.maintenance.error.nextMaintenance.notNull}")
        LocalDate nextMaintenance
) {
}
