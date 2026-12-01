
package com.ingescompany.doofplus.platform.quality.interfaces.acl;

import com.ingescompany.doofplus.platform.quality.application.queryservices.DeviationQueryService;
import com.ingescompany.doofplus.platform.quality.domain.model.aggregates.Deviation;
import com.ingescompany.doofplus.platform.quality.domain.model.queries.GetAllDeviationsQuery;
import com.ingescompany.doofplus.platform.quality.domain.model.valueobjects.DeviationStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QualityContextFacade {

    private final DeviationQueryService deviationQueryService;

    public QualityContextFacade(DeviationQueryService deviationQueryService) {
        this.deviationQueryService = deviationQueryService;
    }

    public boolean hasUnresolvedDeviationsByBatchCode(String batchCode) {
        if (batchCode == null || batchCode.isBlank()) {
            return false;
        }

        List<Deviation> deviations = deviationQueryService.handle(
                new GetAllDeviationsQuery(batchCode)
        );

        return deviations.stream().anyMatch(deviation ->
                deviation.getStatus() == DeviationStatus.OPEN
                        || deviation.getStatus() == DeviationStatus.SUBMITTED
        );
    }
}
