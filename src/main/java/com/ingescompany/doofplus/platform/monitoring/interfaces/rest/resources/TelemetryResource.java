package com.ingescompany.doofplus.platform.monitoring.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Reading that ThingsBoard sends for a device.
 *
 * @param deviceId   ThingsBoard device of the sensor
 * @param value      measured value
 * @param recordedAt when it was measured (ISO-8601, optional)
 */
public record TelemetryResource(@Schema(example = "tb-7f3a2c91-coat02-temp") String deviceId, @Schema(example = "24.6") Double value, @Schema(example = "2026-11-20T10:15:00") String recordedAt) {
}
