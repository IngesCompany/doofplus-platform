package com.ingescompany.doofplus.platform.manufacturing.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

/**
 * Close Production Batch resource.
 */
public record CloseProductionBatchResource(
        @Schema(example = "119500") BigDecimal manufacturedQuantityValue,
        @Schema(example = "units") String manufacturedQuantityUnit
) {
}
