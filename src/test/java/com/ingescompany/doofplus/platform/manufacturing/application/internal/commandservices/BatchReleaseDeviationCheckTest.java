package com.ingescompany.doofplus.platform.manufacturing.application.internal.commandservices;

import com.ingescompany.doofplus.platform.manufacturing.application.internal.outboundservices.acl.ExternalQualityService;
import com.ingescompany.doofplus.platform.manufacturing.domain.model.aggregates.ProductionBatch;
import com.ingescompany.doofplus.platform.manufacturing.domain.model.commands.CloseBatchCommand;
import com.ingescompany.doofplus.platform.manufacturing.domain.model.commands.CreateBatchCommand;
import com.ingescompany.doofplus.platform.manufacturing.domain.model.commands.ReleaseBatchCommand;
import com.ingescompany.doofplus.platform.manufacturing.domain.model.valueobjects.BatchNumber;
import com.ingescompany.doofplus.platform.manufacturing.domain.model.valueobjects.BatchStatus;
import com.ingescompany.doofplus.platform.manufacturing.domain.model.valueobjects.Quantity;
import com.ingescompany.doofplus.platform.manufacturing.domain.repositories.ProductionBatchRepository;
import com.ingescompany.doofplus.platform.manufacturing.domain.repositories.ProductionOrderRepository;
import com.ingescompany.doofplus.platform.shared.application.result.ApplicationError;
import com.ingescompany.doofplus.platform.shared.application.result.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * GMP rule of the release of a batch: it is not released while Quality has a deviation on it that is still open or
 * submitted (T242).
 */
class BatchReleaseDeviationCheckTest {

    private ProductionBatchRepository batches;
    private ExternalQualityService quality;
    private ProductionBatchCommandServiceImpl service;
    private ProductionBatch batch;

    @BeforeEach
    void setUp() {
        batches = mock(ProductionBatchRepository.class);
        quality = mock(ExternalQualityService.class);
        service = new ProductionBatchCommandServiceImpl(batches, mock(ProductionOrderRepository.class), quality);
        batch = new ProductionBatch(new CreateBatchCommand(new BatchNumber("B-26041"), 1L,
                new Quantity(new BigDecimal("120000"), "units"), "Line 02", "Alberto Valle"));
        batch.start();
        batch.close(new CloseBatchCommand(7L, new Quantity(new BigDecimal("119500"), "units")));
        when(batches.findById(7L)).thenReturn(Optional.of(batch));
        when(batches.save(any())).thenAnswer(call -> call.getArgument(0));
    }

    @Test
    void aBatchWithUnresolvedDeviationsIsNotReleased() {
        when(quality.hasUnresolvedDeviations("B-26041")).thenReturn(true);

        var result = service.handle(new ReleaseBatchCommand(7L, "María México"));

        assertThat(result).isInstanceOf(Result.Failure.class);
        var error = ((Result.Failure<ProductionBatch, ApplicationError>) result).error();
        assertThat(error.code()).isEqualTo("BUSINESS_RULE_VIOLATION");
        assertThat(batch.getStatus()).isEqualTo(BatchStatus.RELEASE_REQUESTED);
        verify(batches, never()).save(any());
    }

    @Test
    void aBatchWhoseDeviationsAreDispositionedOrClosedIsReleased() {
        when(quality.hasUnresolvedDeviations("B-26041")).thenReturn(false);

        var result = service.handle(new ReleaseBatchCommand(7L, "María México"));

        assertThat(result).isInstanceOf(Result.Success.class);
        assertThat(batch.getStatus()).isEqualTo(BatchStatus.RELEASED);
    }

    @Test
    void anUnknownBatchStillAnswersNotFound() {
        when(batches.findById(99L)).thenReturn(Optional.empty());

        var result = service.handle(new ReleaseBatchCommand(99L, "María México"));

        assertThat(((Result.Failure<ProductionBatch, ApplicationError>) result).error().code()).endsWith("NOT_FOUND");
        verify(quality, never()).hasUnresolvedDeviations(any());
    }
}
