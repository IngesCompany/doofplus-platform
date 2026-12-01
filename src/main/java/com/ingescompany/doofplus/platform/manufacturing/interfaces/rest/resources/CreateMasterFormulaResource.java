package com.ingescompany.doofplus.platform.manufacturing.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

/**
 * Request resource to write a master formula.
 */
public record CreateMasterFormulaResource(
        @Schema(example = "AC500") String productCode,
        @Schema(example = "v4.0") String version,
        @Schema(example = "120000") BigDecimal batchSize,
        List<CreateFormulaItemResource> items
) {
}
