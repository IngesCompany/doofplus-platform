package com.ingescompany.doofplus.platform.manufacturing.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

/**
 * Create Production Batch resource.
 */
public record CreateProductionBatchResource(
        @Schema(example = "B-26090") String batchNumber,
        @Schema(example = "1") Long productionOrderId,
        @Schema(example = "120000") BigDecimal plannedQuantityValue,
        @Schema(example = "units") String plannedQuantityUnit,
        @Schema(example = "Line 02") String line,
        @Schema(example = "Alberto Valle") String owner
) {
}
