package com.ingescompany.doofplus.platform.monitoring.domain.model.queries;

/**
 * Query to retrieve maintenances by equipment ID.
 *
 * @param equipmentId the ID of the equipment
 */
public record GetMaintenancesByEquipmentIdQuery(Long equipmentId) {
}
