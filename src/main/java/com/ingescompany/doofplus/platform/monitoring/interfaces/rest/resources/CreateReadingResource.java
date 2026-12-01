package com.ingescompany.doofplus.platform.monitoring.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Resource to record a telemetry reading.
 */
public record CreateReadingResource(
        @Schema(example = "T-204") String sensorCode,
        @Schema(example = "B-26041") String batchCode,
        @Schema(example = "21.2") Double value,
        @Schema(example = "2026-10-07T08:00:00Z") String recordedAt,
        @Schema(example = "ThingsBoard") String source
) {
}
