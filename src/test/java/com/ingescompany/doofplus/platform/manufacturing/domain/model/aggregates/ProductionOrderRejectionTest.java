package com.ingescompany.doofplus.platform.manufacturing.domain.model.aggregates;

import com.ingescompany.doofplus.platform.manufacturing.domain.model.commands.CreateProductionOrderCommand;
import com.ingescompany.doofplus.platform.manufacturing.domain.model.commands.RejectProductionOrderCommand;
import com.ingescompany.doofplus.platform.manufacturing.domain.model.valueobjects.ProductionOrderStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductionOrderRejectionTest {

    private static ProductionOrder plannedOrder() {
        return new ProductionOrder(new CreateProductionOrderCommand("PO-26041", 1L, "B-26041",
                new BigDecimal("120000"), "Line 02", null, null, List.of()), "AC500");
    }

    @Test
    void aPlannedOrderIsRejectedWithItsReason() {
        var order = plannedOrder();

        order.reject(new RejectProductionOrderCommand(1L, "  The line is under maintenance  "));

        assertThat(order.getStatus()).isEqualTo(ProductionOrderStatus.REJECTED);
        assertThat(order.getRejectionReason()).isEqualTo("The line is under maintenance");
    }

    @Test
    void aRejectedOrderCannotBeApprovedOrStarted() {
        var order = plannedOrder();
        order.reject(new RejectProductionOrderCommand(1L, "Wrong quantity"));

        assertThatThrownBy(() -> order.changeStatus(ProductionOrderStatus.APPROVED))
                .hasMessage("manufacturing.error.order.transition.invalid");
        assertThatThrownBy(() -> order.changeStatus(ProductionOrderStatus.IN_PROGRESS))
                .hasMessage("manufacturing.error.order.transition.invalid");
        assertThat(order.getStatus()).isEqualTo(ProductionOrderStatus.REJECTED);
    }

    @Test
    void onlyAPlannedOrderCanBeRejected() {
        var order = plannedOrder();
        order.changeStatus(ProductionOrderStatus.APPROVED);

        assertThatThrownBy(() -> order.reject(new RejectProductionOrderCommand(1L, "Too late")))
                .hasMessage("manufacturing.error.order.rejection.notPlanned");
        assertThat(order.getStatus()).isEqualTo(ProductionOrderStatus.APPROVED);
        assertThat(order.getRejectionReason()).isNull();
    }

    @Test
    void aPlannedOrderCannotBeRejectedThroughTheStatusChange() {
        var order = plannedOrder();

        assertThatThrownBy(() -> order.changeStatus(ProductionOrderStatus.REJECTED))
                .hasMessage("manufacturing.error.order.transition.invalid");
    }

    @Test
    void theReasonIsRequiredAndHasAtMost500Characters() {
        assertThatThrownBy(() -> new RejectProductionOrderCommand(1L, null))
                .hasMessage("manufacturing.error.order.rejectionReason.notBlank");
        assertThatThrownBy(() -> new RejectProductionOrderCommand(1L, "   "))
                .hasMessage("manufacturing.error.order.rejectionReason.notBlank");
        assertThatThrownBy(() -> new RejectProductionOrderCommand(1L, "x".repeat(501)))
                .hasMessage("manufacturing.error.order.rejectionReason.size");
        assertThat(new RejectProductionOrderCommand(1L, "x".repeat(500)).reason()).hasSize(500);
    }
}
