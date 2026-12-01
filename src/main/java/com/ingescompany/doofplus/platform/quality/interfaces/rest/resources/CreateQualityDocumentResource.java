package com.ingescompany.doofplus.platform.quality.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Body to create a quality document. Enums are accepted in kebab-case, PascalCase or UPPER_SNAKE_CASE;
 * missing values take the defaults of the contract.
 */
public record CreateQualityDocumentResource(
        @Schema(example = "SOP-QA-014") String code,
        @Schema(example = "2.4") String version,
        @Schema(example = "Temperature excursion management") String title,
        @Schema(example = "in-review") String status,
        @Schema(example = "María México") String author,
        @Schema(example = "Alberto Valle") String technicalReviewer,
        @Schema(example = "Lucía Paredes") String approver,
        @Schema(example = "2026-10-06") String changedAt,
        @Schema(example = "Define consistent assessment, containment and documentation of temperature excursions.") String purpose,
        @Schema(example = "Manufacturing lines, controlled storage and connected temperature sensors at the Ate plant.") String scope,
        @Schema(example = "Quarantine affected materials, record duration and maximum temperature, assess product impact and request QA disposition.") String procedure,
        @Schema(example = "Adds IoT evidence linkage and a 30-minute escalation threshold.") String revisionSummary,
        @Schema(example = "12") Integer reviewCycleMonths) {
}
