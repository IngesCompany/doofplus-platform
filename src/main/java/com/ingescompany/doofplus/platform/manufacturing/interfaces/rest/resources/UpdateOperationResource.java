package com.ingescompany.doofplus.platform.manufacturing.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Request resource to record the progress of an operation.
 */
public record UpdateOperationResource(
        @Schema(example = "100") Integer progress,
        @Schema(example = "complete") String status,
        @Schema(example = "EBR-26041-02") String reference
) {
}
