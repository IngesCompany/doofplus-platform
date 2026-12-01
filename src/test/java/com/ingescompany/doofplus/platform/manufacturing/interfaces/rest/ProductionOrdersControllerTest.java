package com.ingescompany.doofplus.platform.manufacturing.interfaces.rest;

import com.ingescompany.doofplus.platform.manufacturing.application.internal.commandservices.ProductionOrderCommandServiceImpl;
import com.ingescompany.doofplus.platform.manufacturing.application.queryservices.ProductionOrderQueryService;
import com.ingescompany.doofplus.platform.manufacturing.domain.model.aggregates.ProductionOrder;
import com.ingescompany.doofplus.platform.manufacturing.domain.model.commands.CreateProductionOrderCommand;
import com.ingescompany.doofplus.platform.manufacturing.domain.model.valueobjects.ProductionOrderStatus;
import com.ingescompany.doofplus.platform.manufacturing.domain.repositories.MasterFormulaRepository;
import com.ingescompany.doofplus.platform.manufacturing.domain.repositories.ProductionOrderRepository;
import com.ingescompany.doofplus.platform.manufacturing.interfaces.rest.resources.ProductionOrderResource;
import com.ingescompany.doofplus.platform.manufacturing.interfaces.rest.resources.RejectProductionOrderResource;
import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * The rejection of a production order through the controller and the real command service (US57).
 */
class ProductionOrdersControllerTest {

    private final ProductionOrderRepository orders = mock(ProductionOrderRepository.class);
    private final ProductionOrdersController controller = new ProductionOrdersController(
            new ProductionOrderCommandServiceImpl(orders, mock(MasterFormulaRepository.class)),
            mock(ProductionOrderQueryService.class));

    private ProductionOrder givenOrder(ProductionOrderStatus status) {
        var order = new ProductionOrder(new CreateProductionOrderCommand("PO-26041", 1L, "B-26041",
                new BigDecimal("120000"), "Line 02", null, null, List.of()), "AC500");
        if (status != ProductionOrderStatus.PLANNED) order.changeStatus(status);
        when(orders.findById(7L)).thenReturn(Optional.of(order));
        when(orders.save(any(ProductionOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));
        return order;
    }

    @Test
    void aPlannedOrderIsRejectedAndTheResponseShowsTheReason() {
        givenOrder(ProductionOrderStatus.PLANNED);

        var response = controller.rejectProductionOrder(7L, new RejectProductionOrderResource("Line under maintenance"));

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        var body = (ProductionOrderResource) response.getBody();
        assertThat(body.status()).isEqualTo("REJECTED");
        assertThat(body.rejectionReason()).isEqualTo("Line under maintenance");
        verify(orders).save(any(ProductionOrder.class));
    }

    @Test
    void anOrderThatIsNoLongerPlannedAnswersConflict() {
        givenOrder(ProductionOrderStatus.APPROVED);

        var response = controller.rejectProductionOrder(7L, new RejectProductionOrderResource("Too late"));

        assertThat(response.getStatusCode().value()).isEqualTo(409);
        assertThat(response.getBody()).isInstanceOf(ProblemDetail.class);
        verify(orders, never()).save(any(ProductionOrder.class));
    }

    @Test
    void anOrderThatDoesNotExistAnswersNotFound() {
        when(orders.findById(anyLong())).thenReturn(Optional.empty());

        var response = controller.rejectProductionOrder(404L, new RejectProductionOrderResource("Any reason"));

        assertThat(response.getStatusCode().value()).isEqualTo(404);
        var problem = (ProblemDetail) response.getBody();
        assertThat(problem.getProperties()).containsEntry("code", "PRODUCTIONORDER_NOT_FOUND");
    }

    @Test
    void aRejectionWithoutReasonIsABadRequest() {
        // The IllegalArgumentException becomes a 400 in GlobalExceptionHandler.
        assertThatThrownBy(() -> controller.rejectProductionOrder(7L, new RejectProductionOrderResource(" ")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("manufacturing.error.order.rejectionReason.notBlank");
        assertThatThrownBy(() -> controller.rejectProductionOrder(7L, null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
