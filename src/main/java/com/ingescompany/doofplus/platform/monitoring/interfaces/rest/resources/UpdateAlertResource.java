package com.ingescompany.doofplus.platform.monitoring.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Resource to update a monitoring alert.
 */
public record UpdateAlertResource(
        @Schema(example = "ALT-26031") String code,
        @Schema(example = "T-204") String sensorCode,
        @Schema(example = "EQ-COAT-02") String equipmentCode,
        @Schema(example = "critical") String severity,
        @Schema(example = "acknowledged") String status,
        @Schema(example = "Temperature excursion") String title,
        @Schema(example = "T-204 exceeded 25 °C at 10:13 UTC (27.8 °C peak); above 25 °C for 12 min (10:12–10:24).") String detail,
        @Schema(example = "B-26041") String batchCode,
        @Schema(example = "Alberto Valle") String acknowledgedBy,
        @Schema(example = "2026-10-07T10:24:00Z") String acknowledgedAt,
        @Schema(example = "Coating paused; B-26041 held; QA notified.") String responseNote,
        @Schema(example = "DEV-26017") String linkedRecord
) {
}
