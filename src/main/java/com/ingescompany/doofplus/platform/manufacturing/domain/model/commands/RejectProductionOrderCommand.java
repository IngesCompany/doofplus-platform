package com.ingescompany.doofplus.platform.manufacturing.domain.model.commands;

/**
 * Command to reject a planned production order (US57).
 *
 * @param productionOrderId order identifier
 * @param reason            why the order is rejected, at most 500 characters
 */
public record RejectProductionOrderCommand(Long productionOrderId, String reason) {
    public static final int MAX_REASON_LENGTH = 500;

    public RejectProductionOrderCommand {
        if (productionOrderId == null || productionOrderId <= 0) throw new IllegalArgumentException("manufacturing.error.id.invalid");
        if (reason == null || reason.isBlank()) throw new IllegalArgumentException("manufacturing.error.order.rejectionReason.notBlank");
        reason = reason.trim();
        if (reason.length() > MAX_REASON_LENGTH) throw new IllegalArgumentException("manufacturing.error.order.rejectionReason.size");
    }
}
