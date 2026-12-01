package com.ingescompany.doofplus.platform.manufacturing.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

/**
 * Request resource to plan a production order. Dates use ISO-8601.
 */
public record CreateProductionOrderResource(
        @Schema(example = "PO-26090") String code,
        @Schema(example = "1") Long formulaId,
        @Schema(example = "B-26090") String batchCode,
        @Schema(example = "120000") BigDecimal plannedQuantity,
        @Schema(example = "Line 02") String line,
        @Schema(example = "2026-10-07T06:00:00Z") String plannedStart,
        @Schema(example = "2026-10-07T16:00:00Z") String plannedEnd,
        List<CreateOperationResource> operations
) {
}
