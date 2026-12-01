package com.ingescompany.doofplus.platform.quality.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Body to create a capa plan. Enums are accepted in kebab-case, PascalCase or UPPER_SNAKE_CASE;
 * missing values take the defaults of the contract.
 */
public record CreateCapaPlanResource(
        @Schema(example = "CAPA-26009") String code,
        @Schema(example = "Coater control-loop drift") String title,
        @Schema(example = "DEV-26017") String sourceDeviation,
        @Schema(example = "María México") String owner,
        @Schema(example = "Lucía Paredes") String reviewer,
        @Schema(example = "The temperature control loop of the coater drifted after the last tuning") String rootCause,
        @Schema(example = "No temperature excursion across 10 consecutive coating batches. A failed effectiveness check automatically reopens this plan.") String acceptanceCriterion,
        @Schema(example = "2026-10-30") String effectivenessCheckAt,
        @Schema(example = "in-progress") String status) {
}
