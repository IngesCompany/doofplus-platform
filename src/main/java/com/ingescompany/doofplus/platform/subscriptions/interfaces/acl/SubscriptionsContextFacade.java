package com.ingescompany.doofplus.platform.subscriptions.interfaces.acl;

import com.ingescompany.doofplus.platform.subscriptions.application.queryservices.PlanQueryService;
import com.ingescompany.doofplus.platform.subscriptions.application.queryservices.SubscriptionQueryService;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.aggregates.Plan;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.aggregates.Subscription;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.queries.GetAllSubscriptionsByOrganizationIdQuery;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.queries.GetPlanByIdQuery;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.valueobjects.OrganizationId;
import org.springframework.stereotype.Service;

/**
 * Anti-corruption layer of the Subscriptions bounded context.
 * Other bounded contexts read the limits of the plan of an organization through it, without using its model.
 */
@Service
public class SubscriptionsContextFacade {

    private final SubscriptionQueryService subscriptionQueryService;
    private final PlanQueryService planQueryService;

    public SubscriptionsContextFacade(SubscriptionQueryService subscriptionQueryService,
                                      PlanQueryService planQueryService) {
        this.subscriptionQueryService = subscriptionQueryService;
        this.planQueryService = planQueryService;
    }

    /**
     * Maximum number of users of the plan of the current (pending or active) subscription of an organization (US55).
     *
     * @param organizationId the organization
     * @return the user limit of the plan, or 0 when the plan is unlimited or the organization has no current subscription
     */
    public int fetchUserLimitByOrganizationId(Long organizationId) {
        if (organizationId == null || organizationId <= 0) return 0;
        return subscriptionQueryService
                .handle(new GetAllSubscriptionsByOrganizationIdQuery(new OrganizationId(organizationId)))
                .stream()
                .filter(Subscription::isCurrent)
                .findFirst()
                .flatMap(subscription -> planQueryService.handle(new GetPlanByIdQuery(subscription.getPlanId())))
                .map(Plan::getUserLimit)
                .map(limit -> Math.max(limit, 0))
                .orElse(0);
    }
}
