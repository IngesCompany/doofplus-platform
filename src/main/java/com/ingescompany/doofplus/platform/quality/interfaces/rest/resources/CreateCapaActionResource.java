package com.ingescompany.doofplus.platform.quality.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Body to create a capa action. Enums are accepted in kebab-case, PascalCase or UPPER_SNAKE_CASE;
 * missing values take the defaults of the contract.
 */
public record CreateCapaActionResource(
        @Schema(example = "CAPA-26009") String capaCode,
        @Schema(example = "CA-01") String code,
        @Schema(example = "corrective") String type,
        @Schema(example = "Calibrate T-204") String title,
        @Schema(example = "Alberto Valle") String owner,
        @Schema(example = "2026-10-08") String dueAt,
        @Schema(example = "open") String status,
        @Schema(example = "Calibration certificate") String evidence,
        @Schema(example = "false") Boolean evidenceAttached) {
}
