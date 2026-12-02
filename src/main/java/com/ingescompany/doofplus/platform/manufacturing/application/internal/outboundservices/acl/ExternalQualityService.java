package com.ingescompany.doofplus.platform.manufacturing.application.internal.outboundservices.acl;

import com.ingescompany.doofplus.platform.quality.interfaces.acl.QualityContextFacade;
import org.springframework.stereotype.Service;

/**
 * Outbound service of the Manufacturing bounded context that asks the Quality & Compliance bounded context, through
 * its context facade, whether a batch has deviations that quality has not dispositioned yet.
 */
@Service
public class ExternalQualityService {

    private final QualityContextFacade qualityContextFacade;

    /**
     * Creates the service.
     *
     * @param qualityContextFacade the context facade of the Quality & Compliance bounded context
     */
    public ExternalQualityService(QualityContextFacade qualityContextFacade) {
        this.qualityContextFacade = qualityContextFacade;
    }

    /**
     * Tells whether a batch has an open or submitted deviation.
     *
     * @param batchNumber the number of the batch, for example B-26041
     * @return true when quality has not dispositioned every deviation of the batch
     */
    public boolean hasUnresolvedDeviations(String batchNumber) {
        return qualityContextFacade.hasUnresolvedDeviationsByBatchCode(batchNumber);
    }
}
