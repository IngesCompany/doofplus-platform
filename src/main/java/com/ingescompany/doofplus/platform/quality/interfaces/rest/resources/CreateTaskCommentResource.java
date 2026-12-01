package com.ingescompany.doofplus.platform.quality.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Body to create a task comment. Enums are accepted in kebab-case, PascalCase or UPPER_SNAKE_CASE;
 * missing values take the defaults of the contract.
 */
public record CreateTaskCommentResource(
        @Schema(example = "DEV-26017") String recordCode,
        @Schema(example = "Alberto Valle") String author,
        @Schema(example = "AV") String initials,
        @Schema(example = "2026-10-07T10:30:00Z") String postedAt,
        @Schema(example = "@María México coating is paused. Telemetry and the inspection photo are attached. Please assess the product impact.") String text) {
}
