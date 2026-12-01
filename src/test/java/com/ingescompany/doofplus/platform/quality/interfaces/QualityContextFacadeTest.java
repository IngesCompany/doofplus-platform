
package com.ingescompany.doofplus.platform.quality.interfaces;

import com.ingescompany.doofplus.platform.quality.application.queryservices.DeviationQueryService;
import com.ingescompany.doofplus.platform.quality.domain.model.aggregates.Deviation;
import com.ingescompany.doofplus.platform.quality.domain.model.queries.GetAllDeviationsQuery;
import com.ingescompany.doofplus.platform.quality.domain.model.valueobjects.Classification;
import com.ingescompany.doofplus.platform.quality.domain.model.valueobjects.DeviationStatus;
import com.ingescompany.doofplus.platform.quality.interfaces.acl.QualityContextFacade;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QualityContextFacadeTest {

    @Mock
    private DeviationQueryService deviationQueryService;

    @InjectMocks
    private QualityContextFacade qualityContextFacade;

    @Test
    void shouldReturnTrueWhenBatchHasOpenDeviation() {
        when(deviationQueryService.handle(new GetAllDeviationsQuery("LOT-001")))
                .thenReturn(List.of(createDeviation(DeviationStatus.OPEN)));

        assertTrue(qualityContextFacade.hasUnresolvedDeviationsByBatchCode("LOT-001"));
    }

    @Test
    void shouldReturnTrueWhenBatchHasSubmittedDeviation() {
        when(deviationQueryService.handle(new GetAllDeviationsQuery("LOT-001")))
                .thenReturn(List.of(createDeviation(DeviationStatus.SUBMITTED)));

        assertTrue(qualityContextFacade.hasUnresolvedDeviationsByBatchCode("LOT-001"));
    }

    @Test
    void shouldReturnFalseWhenAllDeviationsAreDispositionedOrClosed() {
        when(deviationQueryService.handle(new GetAllDeviationsQuery("LOT-001")))
                .thenReturn(List.of(
                        createDeviation(DeviationStatus.DISPOSITIONED),
                        createDeviation(DeviationStatus.CLOSED)
                ));

        assertFalse(qualityContextFacade.hasUnresolvedDeviationsByBatchCode("LOT-001"));
    }

    @Test
    void shouldReturnFalseWhenBatchHasNoDeviations() {
        when(deviationQueryService.handle(new GetAllDeviationsQuery("LOT-001")))
                .thenReturn(List.of());

        assertFalse(qualityContextFacade.hasUnresolvedDeviationsByBatchCode("LOT-001"));
    }

    @Test
    void shouldReturnFalseWhenBatchCodeIsNullOrBlank() {
        assertFalse(qualityContextFacade.hasUnresolvedDeviationsByBatchCode(null));
        assertFalse(qualityContextFacade.hasUnresolvedDeviationsByBatchCode(""));
        assertFalse(qualityContextFacade.hasUnresolvedDeviationsByBatchCode("   "));
    }

    private Deviation createDeviation(DeviationStatus status) {
        return Deviation.reconstitute(
                1L,
                "DEV-001",
                "Test deviation",
                "LOT-001",
                "ORD-001",
                "Test summary",
                Classification.MINOR,
                "",
                1,
                1,
                1,
                status,
                "",
                "",
                "Tester",
                null,
                "Owner",
                null
        );
    }
}
