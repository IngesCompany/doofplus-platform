package com.ingescompany.doofplus.platform.monitoring.interfaces.rest.resources;

import java.time.LocalDate;

public record MaintenanceResource(
        Long id,
        Long equipmentId,
        LocalDate maintenanceDate,
        String performedBy,
        String workOrder,
        LocalDate nextMaintenance
) {
}
