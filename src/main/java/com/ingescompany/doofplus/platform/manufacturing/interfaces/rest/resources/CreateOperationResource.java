package com.ingescompany.doofplus.platform.manufacturing.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Request resource of an operation of a production order.
 */
public record CreateOperationResource(
        @Schema(example = "1") Integer sequence,
        @Schema(example = "Dispensing") String name,
        @Schema(example = "RM station · Alberto Valle") String equipment
) {
}
