package com.ingescompany.doofplus.platform.monitoring.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Resource to update an equipment item.
 */
public record UpdateEquipmentResource(
        @Schema(example = "EQ-MIX-02") String code,
        @Schema(example = "High-shear mixer") String name,
        @Schema(example = "Glatt VG-400 · SN 48213") String model,
        @Schema(example = "Ate · Line 02") String location,
        @Schema(example = "fit") String calibrationStatus,
        @Schema(example = "2027-03-14") String calibrationDue,
        @Schema(example = "CAL-MIX-0326") String certificate,
        @Schema(example = "2026-11-20") String nextMaintenance,
        @Schema(example = "Jorge Salas") String maintenanceOwner,
        @Schema(example = "WO-2026-0214") String workOrder,
        @Schema(example = "Operational · 1 sensor online") String healthNote
) {
}
