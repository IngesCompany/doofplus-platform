package com.ingescompany.doofplus.platform.quality.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Body to create a audit event. Enums are accepted in kebab-case, PascalCase or UPPER_SNAKE_CASE;
 * missing values take the defaults of the contract.
 */
public record CreateAuditEventResource(
        @Schema(example = "EVT-89416") String eventCode,
        @Schema(example = "2026-10-07T10:32:00Z") String occurredAt,
        @Schema(example = "María México") String actor,
        @Schema(example = "qa-specialist") String actorRole,
        @Schema(example = "Release validation") String event,
        @Schema(example = "B-26041") String record,
        @Schema(example = "Blocked") String result,
        @Schema(example = "Release eligibility") String field,
        @Schema(example = "Pending checks") String before,
        @Schema(example = "Blocked") String after,
        @Schema(example = "Open critical deviation DEV-26017") String reason) {
}
