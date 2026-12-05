package com.ingescompany.doofplus.platform.subscriptions.interfaces.acl;

import com.ingescompany.doofplus.platform.subscriptions.application.queryservices.PlanQueryService;
import com.ingescompany.doofplus.platform.subscriptions.application.queryservices.SubscriptionQueryService;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.aggregates.Plan;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.aggregates.Subscription;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.queries.GetAllSubscriptionsByOrganizationIdQuery;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.queries.GetPlanByIdQuery;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.valueobjects.OrganizationId;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SubscriptionsContextFacadeTest {

    private final SubscriptionQueryService subscriptions = mock(SubscriptionQueryService.class);
    private final PlanQueryService plans = mock(PlanQueryService.class);
    private final SubscriptionsContextFacade facade = new SubscriptionsContextFacade(subscriptions, plans);

    private Subscription subscription(boolean current, boolean inForce, long planId, int userLimit) {
        var subscription = mock(Subscription.class);
        when(subscription.isCurrent()).thenReturn(current);
        when(subscription.isInForce()).thenReturn(inForce);
        when(subscription.getPlanId()).thenReturn(planId);
        var plan = mock(Plan.class);
        when(plan.getUserLimit()).thenReturn(userLimit);
        when(plans.handle(new GetPlanByIdQuery(planId))).thenReturn(Optional.of(plan));
        return subscription;
    }

    private void givenSubscriptions(Subscription... organizationSubscriptions) {
        when(subscriptions.handle(new GetAllSubscriptionsByOrganizationIdQuery(new OrganizationId(1L))))
                .thenReturn(List.of(organizationSubscriptions));
    }

    @Test
    void theCurrentSubscriptionShouldGiveTheUserLimitOfItsPlan() {
        givenSubscriptions(subscription(true, true, 3L, 10));

        assertThat(facade.fetchUserLimitByOrganizationId(1L)).isEqualTo(10);
    }

    @Test
    void anUnlimitedPlanShouldGiveZero() {
        givenSubscriptions(subscription(true, true, 3L, 0));

        assertThat(facade.fetchUserLimitByOrganizationId(1L)).isZero();
    }

    @Test
    void aCancelledSubscriptionShouldKeepTheUserLimitOfItsPlanUntilItExpires() {
        givenSubscriptions(subscription(false, true, 3L, 10));

        assertThat(facade.fetchUserLimitByOrganizationId(1L)).isEqualTo(10);
    }

    @Test
    void theCurrentSubscriptionShouldWinOverACancelledOne() {
        givenSubscriptions(subscription(false, true, 3L, 10), subscription(true, true, 4L, 0));

        assertThat(facade.fetchUserLimitByOrganizationId(1L)).isZero();
    }

    @Test
    void anOrganizationWithoutSubscriptionInForceShouldNotInviteMembers() {
        givenSubscriptions(subscription(false, false, 3L, 10));

        assertThat(facade.fetchUserLimitByOrganizationId(1L)).isEqualTo(SubscriptionsContextFacade.NO_SUBSCRIPTION_IN_FORCE);
        assertThat(facade.fetchUserLimitByOrganizationId(2L)).isEqualTo(SubscriptionsContextFacade.NO_SUBSCRIPTION_IN_FORCE);
        assertThat(facade.fetchUserLimitByOrganizationId(null)).isEqualTo(SubscriptionsContextFacade.NO_SUBSCRIPTION_IN_FORCE);
    }
}
