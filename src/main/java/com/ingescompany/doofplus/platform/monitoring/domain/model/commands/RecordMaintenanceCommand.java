package com.ingescompany.doofplus.platform.monitoring.domain.model.commands;

import java.time.LocalDate;

public record RecordMaintenanceCommand(
        Long equipmentId,
        LocalDate maintenanceDate,
        String performedBy,
        String workOrder,
        LocalDate nextMaintenance
)
{ }
