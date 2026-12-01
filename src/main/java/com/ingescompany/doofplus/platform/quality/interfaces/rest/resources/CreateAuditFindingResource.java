package com.ingescompany.doofplus.platform.quality.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Body to create a audit finding. Enums are accepted in kebab-case, PascalCase or UPPER_SNAKE_CASE;
 * missing values take the defaults of the contract.
 */
public record CreateAuditFindingResource(
        @Schema(example = "AUD-26004") String auditCode,
        @Schema(example = "F-01") String code,
        @Schema(example = "Calibration records") String title,
        @Schema(example = "major") String classification,
        @Schema(example = "Jorge Salas") String owner,
        @Schema(example = "2026-10-09") String dueAt,
        @Schema(example = "evidence-pending") String status,
        @Schema(example = "Supplier temperature probe calibration certificates were not available for two instruments.") String observation,
        @Schema(example = "Calibration register attached; signed certificates requested from the supplier.") String response,
        @Schema(example = "Independent reviewer verifies current certificates and traceable calibration dates.") String closureRequirement) {
}
