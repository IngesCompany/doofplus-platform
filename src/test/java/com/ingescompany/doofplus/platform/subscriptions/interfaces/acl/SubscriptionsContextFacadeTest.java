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

    private void givenSubscription(boolean current, int userLimit) {
        var subscription = mock(Subscription.class);
        when(subscription.isCurrent()).thenReturn(current);
        when(subscription.getPlanId()).thenReturn(3L);
        var plan = mock(Plan.class);
        when(plan.getUserLimit()).thenReturn(userLimit);
        when(subscriptions.handle(new GetAllSubscriptionsByOrganizationIdQuery(new OrganizationId(1L))))
                .thenReturn(List.of(subscription));
        when(plans.handle(new GetPlanByIdQuery(3L))).thenReturn(Optional.of(plan));
    }

    @Test
    void theCurrentSubscriptionShouldGiveTheUserLimitOfItsPlan() {
        givenSubscription(true, 10);

        assertThat(facade.fetchUserLimitByOrganizationId(1L)).isEqualTo(10);
    }

    @Test
    void anUnlimitedPlanShouldGiveZero() {
        givenSubscription(true, 0);

        assertThat(facade.fetchUserLimitByOrganizationId(1L)).isZero();
    }

    @Test
    void anOrganizationWithoutCurrentSubscriptionShouldGiveZero() {
        givenSubscription(false, 10);

        assertThat(facade.fetchUserLimitByOrganizationId(1L)).isZero();
        assertThat(facade.fetchUserLimitByOrganizationId(null)).isZero();
    }
}
