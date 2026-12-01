package com.ingescompany.doofplus.platform.quality.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Body to create a traceability gap. Enums are accepted in kebab-case, PascalCase or UPPER_SNAKE_CASE;
 * missing values take the defaults of the contract.
 */
public record CreateTraceabilityGapResource(
        @Schema(example = "B-26029") String batchCode,
        @Schema(example = "Ibuprofen 200 mg") String product,
        @Schema(example = "Line clearance signature") String missingRecord,
        @Schema(example = "missing: line clearance signed by the production supervisor (step 3 of MFR-IB200 v2.0).") String detail,
        @Schema(example = "open") String status) {
}
