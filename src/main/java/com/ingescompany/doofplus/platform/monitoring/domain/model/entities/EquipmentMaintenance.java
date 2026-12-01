package com.ingescompany.doofplus.platform.monitoring.domain.model.entities;

import java.time.LocalDate;

public record EquipmentMaintenance(
        Long id,
        Long equipmentId,
        LocalDate maintenanceDate,
        String performedBy,
        String workOrder,
        LocalDate nextMaintenance
) {
    public EquipmentMaintenance {
        if (equipmentId == null) {
            throw new IllegalArgumentException("monitoring.maintenance.error.equipmentId.notNull");
        }
        if (maintenanceDate == null) {
            throw new IllegalArgumentException("monitoring.maintenance.error.date.notNull");
        }
        if (performedBy == null || performedBy.isBlank()) {
            throw new IllegalArgumentException("monitoring.maintenance.error.performedBy.notBlank");
        }
        if (workOrder == null || workOrder.isBlank()) {
            throw new IllegalArgumentException("monitoring.maintenance.error.workOrder.notBlank");
        }
        if (nextMaintenance == null || !nextMaintenance.isAfter(maintenanceDate)) {
            throw new IllegalArgumentException("monitoring.maintenance.error.nextMaintenance.invalid");
        }
    }
}
