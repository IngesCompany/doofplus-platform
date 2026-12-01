package com.ingescompany.doofplus.platform.monitoring.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Resource to create an IoT sensor.
 */
public record CreateSensorResource(
        @Schema(example = "T-204") String code,
        @Schema(example = "tb-7f3a2c91-coat02-temp") String deviceId,
        @Schema(example = "temperature") String type,
        @Schema(example = "°C") String unit,
        @Schema(example = "EQ-COAT-02") String equipmentCode,
        @Schema(example = "18") Double lowerLimit,
        @Schema(example = "25") Double upperLimit,
        @Schema(example = "active") String status,
        @Schema(example = "B-26041") String assignedBatch
) {
}
