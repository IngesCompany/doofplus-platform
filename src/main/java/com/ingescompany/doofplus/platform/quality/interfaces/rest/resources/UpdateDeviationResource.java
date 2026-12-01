package com.ingescompany.doofplus.platform.quality.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Body to update a deviation. Enums are accepted in kebab-case, PascalCase or UPPER_SNAKE_CASE;
 * missing values take the defaults of the contract.
 */
public record UpdateDeviationResource(
        @Schema(example = "DEV-26017") String code,
        @Schema(example = "Temperature excursion during coating") String title,
        @Schema(example = "B-26041") String batchCode,
        @Schema(example = "PO-26041") String orderCode,
        @Schema(example = "Coater EQ-COAT-02 exceeded 25 °C for 12 minutes.") String summary,
        @Schema(example = "major") String classification,
        @Schema(example = "Batch held; coating paused; QC sampling requested.") String containment,
        @Schema(example = "4") Integer severity,
        @Schema(example = "3") Integer likelihood,
        @Schema(example = "2") Integer detectability,
        @Schema(example = "open") String status,
        @Schema(example = "Equipment failure") String rootCause,
        @Schema(example = "CAPA-26009") String capaCode,
        @Schema(example = "Alberto Valle") String reportedBy,
        @Schema(example = "2026-10-07T10:26:00Z") String reportedAt,
        @Schema(example = "María México") String owner,
        @Schema(example = "2026-10-07T14:00:00Z") String dueAt) {
}
