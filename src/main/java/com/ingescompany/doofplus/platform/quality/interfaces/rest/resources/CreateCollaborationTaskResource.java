package com.ingescompany.doofplus.platform.quality.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Body to create a collaboration task. Enums are accepted in kebab-case, PascalCase or UPPER_SNAKE_CASE;
 * missing values take the defaults of the contract.
 */
public record CreateCollaborationTaskResource(
        @Schema(example = "Assess product impact") String title,
        @Schema(example = "DEV-26017 · B-26041") String recordCode,
        @Schema(example = "Temperature excursion") String detail,
        @Schema(example = "María México") String owner,
        @Schema(example = "2026-10-07T14:00:00Z") String dueAt,
        @Schema(example = "to-do") String status) {
}
