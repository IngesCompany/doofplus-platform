package com.ingescompany.doofplus.platform.manufacturing.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Request resource to change the status of a production order.
 */
public record ChangeProductionOrderStatusResource(
        @Schema(example = "approved") String status
) {
}
