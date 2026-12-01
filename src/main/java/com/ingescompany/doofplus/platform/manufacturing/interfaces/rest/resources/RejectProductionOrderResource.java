package com.ingescompany.doofplus.platform.manufacturing.interfaces.rest.resources;

/**
 * Request resource to reject a planned production order.
 *
 * @param reason why the order is rejected
 */
public record RejectProductionOrderResource(
        String reason
) {
}
