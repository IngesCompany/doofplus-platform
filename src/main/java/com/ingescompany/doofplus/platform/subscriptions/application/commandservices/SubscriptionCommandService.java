package com.ingescompany.doofplus.platform.subscriptions.application.commandservices;

import com.ingescompany.doofplus.platform.subscriptions.domain.model.aggregates.Subscription;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.commands.CancelSubscriptionCommand;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.commands.ChangeSubscriptionPlanCommand;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.commands.CreateSubscriptionCommand;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.commands.ExpireSubscriptionsCommand;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.commands.PaySubscriptionCommand;
import com.ingescompany.doofplus.platform.shared.application.result.ApplicationError;
import com.ingescompany.doofplus.platform.shared.application.result.Result;

/**
 * Application service contract for subscription command operations.
 *
 * @since 1.0
 */
public interface SubscriptionCommandService {
    /**
     * Handles the selection of a plan by an organization (US51).
     *
     * @param command create command
     * @return the pending subscription, or a failure when the plan does not exist or the organization is already subscribed
     */
    Result<Subscription, ApplicationError> handle(CreateSubscriptionCommand command);

    /**
     * Handles the payment of the next billing period with Niubiz (US52). An approved payment activates
     * a pending subscription or renews an active one; a rejected payment is recorded and reported.
     * When the gateway is not available, nothing is recorded.
     *
     * @param command pay command
     * @return the paid subscription, or a failure when it or its plan does not exist, it is not pending
     *         or active, the gateway rejects the charge or the gateway is not available
     */
    Result<Subscription, ApplicationError> handle(PaySubscriptionCommand command);



    /**
     * Handles the cancellation of an active subscription (US53).
     *
     * @param command cancel command
     * @return the cancelled subscription, or a failure when it does not exist or is not active
     */
    Result<Subscription, ApplicationError> handle(CancelSubscriptionCommand command);

    /**
     * Changes the plan and the billing cycle of a pending or active subscription (US53).
     *
     * @param command the change plan command
     * @return the updated subscription, or not found when the subscription or the plan do not exist,
     * or a conflict when the subscription is not pending or active
     */
    Result<Subscription, ApplicationError> handle(ChangeSubscriptionPlanCommand command);

    /**
     * Expires the active or cancelled subscriptions whose paid period has ended without a renewal (US53).
     * An expired subscription can no longer be paid, and the organization can select a plan again.
     *
     * @param command the expire command with the current date
     * @return the number of subscriptions that expired
     */
    int handle(ExpireSubscriptionsCommand command);
}
