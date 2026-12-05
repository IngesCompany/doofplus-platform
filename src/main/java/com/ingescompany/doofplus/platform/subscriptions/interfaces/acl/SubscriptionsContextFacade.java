package com.ingescompany.doofplus.platform.subscriptions.interfaces.acl;

import com.ingescompany.doofplus.platform.subscriptions.application.queryservices.PlanQueryService;
import com.ingescompany.doofplus.platform.subscriptions.application.queryservices.SubscriptionQueryService;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.aggregates.Plan;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.aggregates.Subscription;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.queries.GetAllSubscriptionsByOrganizationIdQuery;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.queries.GetPlanByIdQuery;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.valueobjects.OrganizationId;
import org.springframework.stereotype.Service;

import java.util.Comparator;

/**
 * Anti-corruption layer of the Subscriptions bounded context.
 * Other bounded contexts read the limits of the plan of an organization through it, without using its model.
 */
@Service
public class SubscriptionsContextFacade {
    /**
     * User limit returned when the organization has no subscription in force: it cannot invite members.
     */
    public static final int NO_SUBSCRIPTION_IN_FORCE = -1;

    private final SubscriptionQueryService subscriptionQueryService;
    private final PlanQueryService planQueryService;

    public SubscriptionsContextFacade(SubscriptionQueryService subscriptionQueryService,
                                      PlanQueryService planQueryService) {
        this.subscriptionQueryService = subscriptionQueryService;
        this.planQueryService = planQueryService;
    }

    /**
     * Maximum number of users of the plan in force of an organization (US55): the plan of its pending or active
     * subscription or, when it cancelled it, of the cancelled one until the end of the paid period (US53).
     *
     * @param organizationId the organization
     * @return the user limit of the plan, 0 when the plan is unlimited, or {@link #NO_SUBSCRIPTION_IN_FORCE} when the
     * organization has no subscription in force (none, or only expired ones)
     */
    public int fetchUserLimitByOrganizationId(Long organizationId) {
        if (organizationId == null || organizationId <= 0) return NO_SUBSCRIPTION_IN_FORCE;
        return subscriptionQueryService
                .handle(new GetAllSubscriptionsByOrganizationIdQuery(new OrganizationId(organizationId)))
                .stream()
                .filter(Subscription::isInForce)
                .min(Comparator.comparing((Subscription subscription) -> !subscription.isCurrent()))
                .flatMap(subscription -> planQueryService.handle(new GetPlanByIdQuery(subscription.getPlanId())))
                .map(Plan::getUserLimit)
                .map(limit -> Math.max(limit, 0))
                .orElse(NO_SUBSCRIPTION_IN_FORCE);
    }
}
