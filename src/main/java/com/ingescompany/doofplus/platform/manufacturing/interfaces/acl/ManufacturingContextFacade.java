package com.ingescompany.doofplus.platform.manufacturing.interfaces.acl;

import com.ingescompany.doofplus.platform.manufacturing.application.queryservices.ProductionBatchQueryService;
import com.ingescompany.doofplus.platform.manufacturing.application.queryservices.ProductionOrderQueryService;
import com.ingescompany.doofplus.platform.manufacturing.domain.model.aggregates.ProductionBatch;
import com.ingescompany.doofplus.platform.manufacturing.domain.model.queries.GetBatchByNumberQuery;
import com.ingescompany.doofplus.platform.manufacturing.domain.model.queries.GetProductionOrderByIdQuery;
import com.ingescompany.doofplus.platform.manufacturing.domain.model.valueobjects.BatchNumber;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Anti-corruption layer that lets other bounded contexts, such as Quality and IoT Monitoring, read production batches
 * without knowing the Manufacturing model. A blank, malformed or unknown batch number reads as a batch that does not
 * exist: no method throws.
 */
@Service
public class ManufacturingContextFacade {

    private final ProductionBatchQueryService productionBatchQueryService;
    private final ProductionOrderQueryService productionOrderQueryService;

    public ManufacturingContextFacade(ProductionBatchQueryService productionBatchQueryService,
                                      ProductionOrderQueryService productionOrderQueryService) {
        this.productionBatchQueryService = productionBatchQueryService;
        this.productionOrderQueryService = productionOrderQueryService;
    }

    /**
     * @param batchNumber the number of the production batch, for example {@code LOT-2026-001}
     * @return whether the production batch exists
     */
    public boolean existsBatchByNumber(String batchNumber) {
        return findBatch(batchNumber).isPresent();
    }

    /**
     * @param batchNumber the number of the production batch
     * @return the status of the batch, for example {@code IN_PROGRESS}, or empty when it does not exist
     */
    public String fetchBatchStatusByNumber(String batchNumber) {
        return findBatch(batchNumber).map(batch -> batch.getStatus().name()).orElse("");
    }

    /**
     * @param batchNumber the number of the production batch
     * @return the code of the production order of the batch, or empty when the batch or its order does not exist
     */
    public String fetchProductionOrderCodeByBatchNumber(String batchNumber) {
        return findBatch(batchNumber)
                .flatMap(batch -> productionOrderQueryService.handle(
                        new GetProductionOrderByIdQuery(batch.getProductionOrderId())))
                .map(order -> order.getCode())
                .orElse("");
    }

    private Optional<ProductionBatch> findBatch(String batchNumber) {
        try {
            return productionBatchQueryService.handle(new GetBatchByNumberQuery(new BatchNumber(batchNumber)));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
