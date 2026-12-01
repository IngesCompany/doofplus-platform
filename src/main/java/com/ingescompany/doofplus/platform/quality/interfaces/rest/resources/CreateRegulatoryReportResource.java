package com.ingescompany.doofplus.platform.quality.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Body to create a regulatory report. Enums are accepted in kebab-case, PascalCase or UPPER_SNAKE_CASE;
 * missing values take the defaults of the contract.
 */
public record CreateRegulatoryReportResource(
        @Schema(example = "RPT-26012") String code,
        @Schema(example = "Batch dossier") String type,
        @Schema(example = "B-26041") String scope,
        @Schema(example = "María México") String owner,
        @Schema(example = "blocked") String status,
        @Schema(example = "Batch release dossier v1.2") String template,
        @Schema(example = "PDF package + CSV appendix") String format,
        @Schema(example = "2026-10-07") String createdAt) {
}
