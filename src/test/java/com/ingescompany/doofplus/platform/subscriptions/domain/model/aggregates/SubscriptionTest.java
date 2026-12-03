package com.ingescompany.doofplus.platform.subscriptions.domain.model.aggregates;

import com.ingescompany.doofplus.platform.subscriptions.domain.model.commands.CreateSubscriptionCommand;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.valueobjects.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SubscriptionTest {

    static Subscription pendingSubscription(BillingCycle billingCycle) {
        return new Subscription(new CreateSubscriptionCommand(new OrganizationId(1L), 1L, billingCycle,
                new PaymentCard("Visa", "4242", "12/2030"), new BillingEmail("billing@andinos.com.pe")));
    }

    @Test
    void changePlanShouldKeepThePeriodAndChangeThePlanAndCycle() {
        var subscription = pendingSubscription(BillingCycle.MONTHLY);
        subscription.activate();
        var paidUntil = subscription.getCurrentPeriodEnd();

        subscription.changePlan(2L, BillingCycle.ANNUAL);

        assertThat(subscription.getPlanId()).isEqualTo(2L);
        assertThat(subscription.getBillingCycle()).isEqualTo(BillingCycle.ANNUAL);
        assertThat(subscription.getCurrentPeriodEnd()).isEqualTo(paidUntil);
    }

    @Test
    void changePlanShouldFailWhenTheSubscriptionIsCancelled() {
        var subscription = pendingSubscription(BillingCycle.MONTHLY);
        subscription.activate();
        subscription.cancel();

        assertThatThrownBy(() -> subscription.changePlan(2L, BillingCycle.ANNUAL))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void newSubscriptionShouldBePendingWithAutoRenew() {
        var subscription = pendingSubscription(BillingCycle.MONTHLY);

        assertThat(subscription.getStatus()).isEqualTo(SubscriptionStatus.PENDING);
        assertThat(subscription.isAutoRenew()).isTrue();
        assertThat(subscription.isCurrent()).isTrue();
        assertThat(subscription.getCurrentPeriodStart()).isNull();
    }

    @Test
    void activateShouldStartAMonthlyPeriod() {
        var subscription = pendingSubscription(BillingCycle.MONTHLY);

        subscription.activate();

        assertThat(subscription.getStatus()).isEqualTo(SubscriptionStatus.ACTIVE);
        assertThat(subscription.getCurrentPeriodStart()).isEqualTo(LocalDate.now());
        assertThat(subscription.getCurrentPeriodEnd()).isEqualTo(LocalDate.now().plusMonths(1));
    }

    @Test
    void activateShouldStartAnAnnualPeriod() {
        var subscription = pendingSubscription(BillingCycle.ANNUAL);

        subscription.activate();

        assertThat(subscription.getCurrentPeriodEnd()).isEqualTo(LocalDate.now().plusYears(1));
    }

    @Test
    void activateShouldFailWhenTheSubscriptionIsNotPending() {
        var subscription = pendingSubscription(BillingCycle.MONTHLY);
        subscription.activate();

        assertThatThrownBy(subscription::activate).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void renewShouldExtendTheSubscriptionOnePeriod() {
        var subscription = pendingSubscription(BillingCycle.MONTHLY);
        subscription.activate();
        var previousEnd = subscription.getCurrentPeriodEnd();

        subscription.renew();

        assertThat(subscription.getCurrentPeriodStart()).isEqualTo(previousEnd);
        assertThat(subscription.getCurrentPeriodEnd()).isEqualTo(previousEnd.plusMonths(1));
    }

    @Test
    void renewShouldFailWhenTheSubscriptionIsNotActive() {
        assertThatThrownBy(pendingSubscription(BillingCycle.MONTHLY)::renew).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void cancelShouldKeepThePaidPeriodAndStopTheAutoRenew() {
        var subscription = pendingSubscription(BillingCycle.MONTHLY);
        subscription.activate();
        var periodEnd = subscription.getCurrentPeriodEnd();

        subscription.cancel();

        assertThat(subscription.getStatus()).isEqualTo(SubscriptionStatus.CANCELLED);
        assertThat(subscription.isAutoRenew()).isFalse();
        assertThat(subscription.isCurrent()).isFalse();
        assertThat(subscription.getCurrentPeriodEnd()).isEqualTo(periodEnd);
    }

    @Test
    void cancelShouldFailWhenTheSubscriptionIsNotActive() {
        assertThatThrownBy(pendingSubscription(BillingCycle.MONTHLY)::cancel).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void expireShouldExpireAnActiveSubscriptionOnTheEndOfItsPeriod() {
        var subscription = pendingSubscription(BillingCycle.MONTHLY);
        subscription.activate();

        var expired = subscription.expireIfPeriodEnded(subscription.getCurrentPeriodEnd());

        assertThat(expired).isTrue();
        assertThat(subscription.getStatus()).isEqualTo(SubscriptionStatus.EXPIRED);
        assertThat(subscription.isAutoRenew()).isFalse();
        assertThat(subscription.isCurrent()).isFalse();
    }

    @Test
    void expireShouldExpireACancelledSubscriptionAfterTheEndOfItsPeriod() {
        var subscription = pendingSubscription(BillingCycle.MONTHLY);
        subscription.activate();
        subscription.cancel();

        var expired = subscription.expireIfPeriodEnded(subscription.getCurrentPeriodEnd().plusDays(3));

        assertThat(expired).isTrue();
        assertThat(subscription.getStatus()).isEqualTo(SubscriptionStatus.EXPIRED);
    }

    @Test
    void expireShouldKeepAnActiveSubscriptionWithinItsPaidPeriod() {
        var subscription = pendingSubscription(BillingCycle.MONTHLY);
        subscription.activate();

        var expired = subscription.expireIfPeriodEnded(subscription.getCurrentPeriodEnd().minusDays(1));

        assertThat(expired).isFalse();
        assertThat(subscription.getStatus()).isEqualTo(SubscriptionStatus.ACTIVE);
    }

    @Test
    void expireShouldKeepAPendingSubscription() {
        var subscription = pendingSubscription(BillingCycle.MONTHLY);

        var expired = subscription.expireIfPeriodEnded(LocalDate.now().plusYears(2));

        assertThat(expired).isFalse();
        assertThat(subscription.getStatus()).isEqualTo(SubscriptionStatus.PENDING);
    }

    @Test
    void expiredSubscriptionShouldNotBeRenewedOrCancelled() {
        var subscription = pendingSubscription(BillingCycle.MONTHLY);
        subscription.activate();
        subscription.expireIfPeriodEnded(subscription.getCurrentPeriodEnd());

        assertThatThrownBy(subscription::renew).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(subscription::cancel).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> subscription.changePlan(2L, BillingCycle.ANNUAL)).isInstanceOf(IllegalStateException.class);
    }
}
