package com.ingescompany.doofplus.platform.quality.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Body to update a evidence. Enums are accepted in kebab-case, PascalCase or UPPER_SNAKE_CASE;
 * missing values take the defaults of the contract.
 */
public record UpdateEvidenceResource(
        @Schema(example = "DEV-26017") String recordCode,
        @Schema(example = "Telemetry_T-204_1007.csv") String fileName,
        @Schema(example = "Sensor T-204 · 10:12–10:24 UTC · 12 KB") String detail,
        @Schema(example = "attached") String status) {
}
