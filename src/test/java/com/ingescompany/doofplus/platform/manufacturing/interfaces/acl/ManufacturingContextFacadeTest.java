package com.ingescompany.doofplus.platform.manufacturing.interfaces.acl;

import com.ingescompany.doofplus.platform.manufacturing.application.queryservices.ProductionBatchQueryService;
import com.ingescompany.doofplus.platform.manufacturing.application.queryservices.ProductionOrderQueryService;
import com.ingescompany.doofplus.platform.manufacturing.domain.model.aggregates.ProductionBatch;
import com.ingescompany.doofplus.platform.manufacturing.domain.model.aggregates.ProductionOrder;
import com.ingescompany.doofplus.platform.manufacturing.domain.model.commands.CreateBatchCommand;
import com.ingescompany.doofplus.platform.manufacturing.domain.model.queries.GetBatchByNumberQuery;
import com.ingescompany.doofplus.platform.manufacturing.domain.model.queries.GetProductionOrderByIdQuery;
import com.ingescompany.doofplus.platform.manufacturing.domain.model.valueobjects.BatchNumber;
import com.ingescompany.doofplus.platform.manufacturing.domain.model.valueobjects.Quantity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ManufacturingContextFacadeTest {

    private final ProductionBatchQueryService batches = mock(ProductionBatchQueryService.class);
    private final ProductionOrderQueryService orders = mock(ProductionOrderQueryService.class);
    private final ManufacturingContextFacade facade = new ManufacturingContextFacade(batches, orders);

    private void givenBatch(String number, Long orderId) {
        var batch = new ProductionBatch(new CreateBatchCommand(new BatchNumber(number), orderId,
                new Quantity(new BigDecimal("1000"), "units"), "Line 01", "Maria"));
        when(batches.handle(new GetBatchByNumberQuery(new BatchNumber(number)))).thenReturn(Optional.of(batch));
    }

    @Test
    void anExistingBatchShouldGiveItsStatusAndTheCodeOfItsOrder() {
        givenBatch("LOT-001", 7L);
        var order = mock(ProductionOrder.class);
        when(order.getCode()).thenReturn("PO-26041");
        when(orders.handle(new GetProductionOrderByIdQuery(7L))).thenReturn(Optional.of(order));

        assertThat(facade.existsBatchByNumber("LOT-001")).isTrue();
        assertThat(facade.fetchBatchStatusByNumber("LOT-001")).isEqualTo("PLANNED");
        assertThat(facade.fetchProductionOrderCodeByBatchNumber("LOT-001")).isEqualTo("PO-26041");
    }

    @Test
    void anUnknownBatchShouldNotExist() {
        when(batches.handle(any(GetBatchByNumberQuery.class))).thenReturn(Optional.empty());

        assertThat(facade.existsBatchByNumber("LOT-404")).isFalse();
        assertThat(facade.fetchBatchStatusByNumber("LOT-404")).isEmpty();
        assertThat(facade.fetchProductionOrderCodeByBatchNumber("LOT-404")).isEmpty();
    }

    @Test
    void aBlankOrMalformedBatchNumberShouldNotExistAndNotThrow() {
        assertThat(facade.existsBatchByNumber(null)).isFalse();
        assertThat(facade.existsBatchByNumber(" ")).isFalse();
        assertThat(facade.fetchBatchStatusByNumber("LOT 001!")).isEmpty();
        verify(batches, never()).handle(any(GetBatchByNumberQuery.class));
    }

    @Test
    void aBatchWhoseOrderDoesNotExistShouldGiveAnEmptyOrderCode() {
        givenBatch("LOT-002", 9L);
        when(orders.handle(any(GetProductionOrderByIdQuery.class))).thenReturn(Optional.empty());

        assertThat(facade.fetchProductionOrderCodeByBatchNumber("LOT-002")).isEmpty();
    }
}
