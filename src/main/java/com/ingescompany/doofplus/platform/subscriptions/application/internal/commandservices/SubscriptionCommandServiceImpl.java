package com.ingescompany.doofplus.platform.subscriptions.application.internal.commandservices;

import com.ingescompany.doofplus.platform.subscriptions.application.commandservices.SubscriptionCommandService;
import com.ingescompany.doofplus.platform.subscriptions.application.internal.outboundservices.acl.ExternalOrganizationService;
import com.ingescompany.doofplus.platform.subscriptions.application.internal.outboundservices.paymentgateway.PaymentGateway;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.aggregates.Subscription;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.commands.CancelSubscriptionCommand;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.commands.ChangeSubscriptionPlanCommand;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.commands.CreateSubscriptionCommand;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.commands.ExpireSubscriptionsCommand;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.commands.PaySubscriptionCommand;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.entities.Payment;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.valueobjects.SubscriptionStatus;
import com.ingescompany.doofplus.platform.subscriptions.domain.repositories.PlanRepository;
import com.ingescompany.doofplus.platform.subscriptions.domain.repositories.SubscriptionRepository;
import com.ingescompany.doofplus.platform.shared.application.result.ApplicationError;
import com.ingescompany.doofplus.platform.shared.application.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.function.Consumer;

/**
 * Application service for subscription command operations.
 * Checks that the selected plan exists and that the organization has a single
 * current subscription, and delegates the state transitions to the aggregate.
 *
 * @since 1.0
 */
@Slf4j
@Service
public class SubscriptionCommandServiceImpl implements SubscriptionCommandService {
    private static final List<SubscriptionStatus> CURRENT_STATUSES = List.of(SubscriptionStatus.PENDING, SubscriptionStatus.ACTIVE);
    private static final List<SubscriptionStatus> EXPIRABLE_STATUSES = List.of(SubscriptionStatus.ACTIVE, SubscriptionStatus.CANCELLED);
    private final SubscriptionRepository subscriptionRepository;
    private final PlanRepository planRepository;
    private final PaymentGateway paymentGateway;
    private final ExternalOrganizationService externalOrganizationService;

    public SubscriptionCommandServiceImpl(SubscriptionRepository subscriptionRepository, PlanRepository planRepository,
                                          PaymentGateway paymentGateway,
                                          ExternalOrganizationService externalOrganizationService) {
        this.subscriptionRepository = subscriptionRepository;
        this.planRepository = planRepository;
        this.paymentGateway = paymentGateway;
        this.externalOrganizationService = externalOrganizationService;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public Result<Subscription, ApplicationError> handle(CreateSubscriptionCommand command) {
        if (!planRepository.existsById(command.planId())) {
            log.warn("Plan not found: planId={}", command.planId());
            return Result.failure(ApplicationError.notFound("Plan", command.planId().toString()));
        }
        if (!externalOrganizationService.existsOrganization(command.organizationId())) {
            log.warn("Organization not found: organizationId={}", command.organizationId().value());
            return Result.failure(ApplicationError.notFound("Organization", command.organizationId().value().toString()));
        }
        if (subscriptionRepository.existsByOrganizationIdAndStatusIn(command.organizationId(), CURRENT_STATUSES)) {
            log.warn("Organization already subscribed: organizationId={}", command.organizationId().value());
            return Result.failure(ApplicationError.conflict("Subscription",
                    "Organization %d already has a pending or active subscription".formatted(command.organizationId().value())));
        }
        var createdSubscription = subscriptionRepository.save(new Subscription(command));
        log.info("Subscription created: organizationId={}, planId={}, id={}",
                command.organizationId().value(), command.planId(), createdSubscription.getId());
        return Result.success(createdSubscription);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public Result<Subscription, ApplicationError> handle(PaySubscriptionCommand command) {
        var found = subscriptionRepository.findById(command.subscriptionId());
        if (found.isEmpty()) {
            log.warn("Subscription not found: id={}", command.subscriptionId());
            return Result.failure(ApplicationError.notFound("Subscription", command.subscriptionId().toString()));
        }
        var subscription = found.get();
        if (!subscription.isCurrent()) {
            log.warn("Subscription cannot be paid: id={}, status={}", subscription.getId(), subscription.getStatus());
            return Result.failure(ApplicationError.invalidState("Subscription",
                    "Only a pending or active subscription can be paid"));
        }
        var plan = planRepository.findById(subscription.getPlanId());
        if (plan.isEmpty()) {
            log.warn("Plan not found: planId={}", subscription.getPlanId());
            return Result.failure(ApplicationError.notFound("Plan", subscription.getPlanId().toString()));
        }
        var payment = new Payment(subscription.nextInvoiceNumber(), plan.get().getPrice(subscription.getBillingCycle()));
        var authorization = paymentGateway.authorize(payment.getAmount(), command.cardToken());
        if (authorization.unavailable()) {
            log.warn("Payment gateway unavailable: subscriptionId={}, reason={}", subscription.getId(), authorization.message());
            return Result.failure(ApplicationError.serviceUnavailable("payment-gateway", authorization.message()));
        }
        if (authorization.approved()) {
            payment.approve(authorization.transactionId());
            subscription.applyApprovedPayment();
        } else {
            payment.reject(authorization.message());
        }
        subscription.recordPayment(payment);
        var paidSubscription = subscriptionRepository.save(subscription);
        if (!authorization.approved()) {
            log.warn("Payment rejected: subscriptionId={}, invoice={}, reason={}",
                    subscription.getId(), payment.getInvoiceNumber(), authorization.message());
            return Result.failure(ApplicationError.businessRuleViolation("payment-rejected", authorization.message()));
        }
        log.info("Payment approved: subscriptionId={}, invoice={}, status={}",
                subscription.getId(), payment.getInvoiceNumber(), paidSubscription.getStatus());
        return Result.success(paidSubscription);
    }



    @Override
    @Transactional
    public Result<Subscription, ApplicationError> handle(CancelSubscriptionCommand command) {
        return transition(command.subscriptionId(), Subscription::cancel);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public Result<Subscription, ApplicationError> handle(ChangeSubscriptionPlanCommand command) {
        if (!planRepository.existsById(command.planId())) {
            log.warn("Plan not found: planId={}", command.planId());
            return Result.failure(ApplicationError.notFound("Plan", command.planId().toString()));
        }
        return transition(command.subscriptionId(),
                subscription -> subscription.changePlan(command.planId(), command.billingCycle()));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public int handle(ExpireSubscriptionsCommand command) {
        var expired = 0;
        for (var subscription : subscriptionRepository.findAllByStatusInAndCurrentPeriodEndOnOrBefore(EXPIRABLE_STATUSES, command.today())) {
            if (!subscription.expireIfPeriodEnded(command.today())) continue;
            subscriptionRepository.save(subscription);
            log.info("Subscription expired: id={}, organizationId={}, periodEnd={}",
                    subscription.getId(), subscription.getOrganizationId().value(), subscription.getCurrentPeriodEnd());
            expired++;
        }
        return expired;
    }

    /**
     * Loads a subscription, applies a state transition and saves it.
     *
     * @param subscriptionId subscription identifier
     * @param transition     aggregate method that changes the state
     * @return the updated subscription, or a failure when it does not exist or the state does not allow the transition
     */
    private Result<Subscription, ApplicationError> transition(Long subscriptionId, Consumer<Subscription> transition) {
        var subscription = subscriptionRepository.findById(subscriptionId);
        if (subscription.isEmpty()) {
            log.warn("Subscription not found: id={}", subscriptionId);
            return Result.failure(ApplicationError.notFound("Subscription", subscriptionId.toString()));
        }
        try {
            transition.accept(subscription.get());
        } catch (IllegalStateException exception) {
            log.warn("Invalid subscription state: id={}, status={}", subscriptionId, subscription.get().getStatus());
            return Result.failure(ApplicationError.invalidState("Subscription", exception.getMessage()));
        }
        var updatedSubscription = subscriptionRepository.save(subscription.get());
        log.info("Subscription updated: id={}, status={}", subscriptionId, updatedSubscription.getStatus());
        return Result.success(updatedSubscription);
    }
}
