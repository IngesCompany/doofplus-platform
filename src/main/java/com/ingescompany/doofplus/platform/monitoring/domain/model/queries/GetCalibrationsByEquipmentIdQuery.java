package com.ingescompany.doofplus.platform.monitoring.domain.model.queries;

/**
 * Query to retrieve calibrations by equipment ID.
 *
 * @param equipmentId the ID of the equipment
 */
public record GetCalibrationsByEquipmentIdQuery(Long equipmentId) {
}
