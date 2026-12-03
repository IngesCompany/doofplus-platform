package com.ingescompany.doofplus.platform.iam.application.internal.outboundservices.acl;

import com.ingescompany.doofplus.platform.subscriptions.interfaces.acl.SubscriptionsContextFacade;
import org.springframework.stereotype.Service;

/**
 * Outbound ACL service of IAM to read plan user limits from Subscriptions.
 */
@Service
public class ExternalSubscriptionService {

    private final SubscriptionsContextFacade subscriptionsContextFacade;

    public ExternalSubscriptionService(SubscriptionsContextFacade subscriptionsContextFacade) {
        this.subscriptionsContextFacade = subscriptionsContextFacade;
    }

    public int fetchUserLimitByOrganizationId(Long organizationId) {
        return subscriptionsContextFacade.fetchUserLimitByOrganizationId(organizationId);
    }
}