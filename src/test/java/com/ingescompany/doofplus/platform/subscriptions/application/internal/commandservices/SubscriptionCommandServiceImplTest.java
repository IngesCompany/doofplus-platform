package com.ingescompany.doofplus.platform.subscriptions.application.internal.commandservices;

import com.ingescompany.doofplus.platform.subscriptions.application.internal.outboundservices.acl.ExternalOrganizationService;
import com.ingescompany.doofplus.platform.subscriptions.application.internal.outboundservices.paymentgateway.PaymentGateway;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.aggregates.Subscription;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.commands.CancelSubscriptionCommand;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.commands.ChangeSubscriptionPlanCommand;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.commands.CreateSubscriptionCommand;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.commands.ExpireSubscriptionsCommand;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.valueobjects.*;
import com.ingescompany.doofplus.platform.subscriptions.domain.repositories.PlanRepository;
import com.ingescompany.doofplus.platform.subscriptions.domain.repositories.SubscriptionRepository;
import com.ingescompany.doofplus.platform.shared.application.result.ApplicationError;
import com.ingescompany.doofplus.platform.shared.application.result.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubscriptionCommandServiceImplTest {

    @Mock
    private SubscriptionRepository subscriptionRepository;
    @Mock
    private PlanRepository planRepository;
    @Mock
    private PaymentGateway paymentGateway;
    @Mock
    private ExternalOrganizationService externalOrganizationService;

    private SubscriptionCommandServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new SubscriptionCommandServiceImpl(subscriptionRepository, planRepository, paymentGateway,
                externalOrganizationService);
    }

    private static CreateSubscriptionCommand createCommand() {
        return new CreateSubscriptionCommand(new OrganizationId(1L), 1L, BillingCycle.MONTHLY,
                new PaymentCard("Visa", "4242", "12/2030"), new BillingEmail("billing@andinos.com.pe"));
    }

    private static ApplicationError error(Result<Subscription, ApplicationError> result) {
        return ((Result.Failure<Subscription, ApplicationError>) result).error();
    }

    @Test
    void createShouldFailWhenThePlanDoesNotExist() {
        when(planRepository.existsById(1L)).thenReturn(false);

        var result = service.handle(createCommand());

        assertThat(error(result).code()).isEqualTo("PLAN_NOT_FOUND");
        verify(subscriptionRepository, never()).save(any());
    }

    @Test
    void createShouldFailWhenTheOrganizationDoesNotExist() {
        when(planRepository.existsById(1L)).thenReturn(true);
        when(externalOrganizationService.existsOrganization(any())).thenReturn(false);

        var result = service.handle(createCommand());

        assertThat(error(result).code()).isEqualTo("ORGANIZATION_NOT_FOUND");
        verify(subscriptionRepository, never()).save(any());
    }

    @Test
    void createShouldFailWhenTheOrganizationIsAlreadySubscribed() {
        when(planRepository.existsById(1L)).thenReturn(true);
        when(externalOrganizationService.existsOrganization(any())).thenReturn(true);
        when(subscriptionRepository.existsByOrganizationIdAndStatusIn(any(), anyCollection())).thenReturn(true);

        var result = service.handle(createCommand());

        assertThat(error(result).code()).isEqualTo("SUBSCRIPTION_CONFLICT");
        verify(subscriptionRepository, never()).save(any());
    }

    @Test
    void createShouldSaveAPendingSubscription() {
        when(planRepository.existsById(1L)).thenReturn(true);
        when(externalOrganizationService.existsOrganization(any())).thenReturn(true);
        when(subscriptionRepository.existsByOrganizationIdAndStatusIn(any(), anyCollection())).thenReturn(false);
        when(subscriptionRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.handle(createCommand());

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.toOptional().orElseThrow().getStatus()).isEqualTo(SubscriptionStatus.PENDING);
    }

    @Test
    void changePlanShouldFailWhenThePlanDoesNotExist() {
        when(planRepository.existsById(5L)).thenReturn(false);

        var result = service.handle(new ChangeSubscriptionPlanCommand(1L, 5L, BillingCycle.ANNUAL));

        assertThat(error(result).code()).isEqualTo("PLAN_NOT_FOUND");
    }

    @Test
    void changePlanShouldSaveTheNewPlanAndCycle() {
        when(planRepository.existsById(2L)).thenReturn(true);
        when(subscriptionRepository.findById(1L)).thenReturn(Optional.of(new Subscription(createCommand())));
        when(subscriptionRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.handle(new ChangeSubscriptionPlanCommand(1L, 2L, BillingCycle.ANNUAL));

        var subscription = result.toOptional().orElseThrow();
        assertThat(subscription.getPlanId()).isEqualTo(2L);
        assertThat(subscription.getBillingCycle()).isEqualTo(BillingCycle.ANNUAL);
    }

    @Test
    void cancelShouldFailWhenTheSubscriptionDoesNotExist() {
        when(subscriptionRepository.findById(9L)).thenReturn(Optional.empty());

        var result = service.handle(new CancelSubscriptionCommand(9L));

        assertThat(error(result).code()).isEqualTo("SUBSCRIPTION_NOT_FOUND");
    }

    @Test
    void cancelShouldReportABusinessRuleViolationWhenTheSubscriptionIsPending() {
        when(subscriptionRepository.findById(1L)).thenReturn(Optional.of(new Subscription(createCommand())));

        var result = service.handle(new CancelSubscriptionCommand(1L));

        assertThat(error(result).code()).isEqualTo("SUBSCRIPTION_STATE_CONFLICT");
        verify(subscriptionRepository, never()).save(any());
    }

    @Test
    void expireShouldSaveOnlyTheSubscriptionsWhosePeriodEnded() {
        var ended = new Subscription(createCommand());
        ended.activate();
        var today = ended.getCurrentPeriodEnd();
        var cancelled = new Subscription(createCommand());
        cancelled.activate();
        cancelled.cancel();
        when(subscriptionRepository.findAllByStatusInAndCurrentPeriodEndOnOrBefore(anyCollection(), eq(today)))
                .thenReturn(List.of(ended, cancelled));

        var expired = service.handle(new ExpireSubscriptionsCommand(today));

        assertThat(expired).isEqualTo(2);
        assertThat(ended.getStatus()).isEqualTo(SubscriptionStatus.EXPIRED);
        assertThat(cancelled.getStatus()).isEqualTo(SubscriptionStatus.EXPIRED);
        verify(subscriptionRepository, times(2)).save(any());
    }

    @Test
    void expireShouldNotSaveWhenNoPeriodEnded() {
        var today = LocalDate.now();
        when(subscriptionRepository.findAllByStatusInAndCurrentPeriodEndOnOrBefore(anyCollection(), eq(today)))
                .thenReturn(List.of());

        var expired = service.handle(new ExpireSubscriptionsCommand(today));

        assertThat(expired).isZero();
        verify(subscriptionRepository, never()).save(any());
    }
}
