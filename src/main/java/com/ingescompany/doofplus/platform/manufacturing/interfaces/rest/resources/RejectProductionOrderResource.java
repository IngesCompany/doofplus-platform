package com.ingescompany.doofplus.platform.manufacturing.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Request resource to reject a planned production order.
 *
 * @param reason why the order is rejected
 */
public record RejectProductionOrderResource(
        @Schema(example = "The line is under preventive maintenance during the planned dates") String reason
) {
}
