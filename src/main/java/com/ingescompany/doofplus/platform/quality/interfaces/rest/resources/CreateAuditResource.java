package com.ingescompany.doofplus.platform.quality.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Body to create a audit. Enums are accepted in kebab-case, PascalCase or UPPER_SNAKE_CASE;
 * missing values take the defaults of the contract.
 */
public record CreateAuditResource(
        @Schema(example = "AUD-26004") String code,
        @Schema(example = "Q4 supplier quality audit") String title,
        @Schema(example = "Oct 05–09, 2026") String period,
        @Schema(example = "3") Integer areasReviewed,
        @Schema(example = "4") Integer areasTotal,
        @Schema(example = "in-progress") String status) {
}
