package com.ingescompany.doofplus.platform.quality.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Body to update a analytical result. Enums are accepted in kebab-case, PascalCase or UPPER_SNAKE_CASE;
 * missing values take the defaults of the contract.
 */
public record UpdateAnalyticalResultResource(
        @Schema(example = "B-26041") String batchCode,
        @Schema(example = "S-26041-01") String sampleCode,
        @Schema(example = "AR-26041") String reportCode,
        @Schema(example = "Assay (HPLC)") String test,
        @Schema(example = "PRT-QC-012 v4") String protocol,
        @Schema(example = "98.7 %") String result,
        @Schema(example = "95.0–105.0 %") String specification,
        @Schema(example = "Elena Paz") String analyst,
        @Schema(example = "within") String status,
        @Schema(example = "requested") String approval) {
}
