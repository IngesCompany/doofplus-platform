package com.ingescompany.doofplus.platform.subscriptions.application.internal.eventhandlers;

import com.ingescompany.doofplus.platform.subscriptions.application.commandservices.SubscriptionCommandService;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.commands.ExpireSubscriptionsCommand;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

/**
 * Expires the subscriptions whose paid period has ended (US53), when the platform starts and every day at midnight.
 */
@Slf4j
@Service
public class SubscriptionExpirationScheduler {
    private final SubscriptionCommandService subscriptionCommandService;

    public SubscriptionExpirationScheduler(SubscriptionCommandService subscriptionCommandService) {
        this.subscriptionCommandService = subscriptionCommandService;
    }

    /**
     * Expires the subscriptions that ended while the platform was stopped.
     *
     * @param event the event published when the application is ready
     */
    @EventListener
    public void on(ApplicationReadyEvent event) {
        expireEndedSubscriptions();
    }

    /**
     * Expires the subscriptions whose paid period ended, every day at midnight.
     */
    @Scheduled(cron = "0 0 0 * * *")
    public void expireEndedSubscriptions() {
        var expired = subscriptionCommandService.handle(new ExpireSubscriptionsCommand(LocalDate.now()));
        if (expired > 0) log.info("{} subscription(s) expired", expired);
    }
}
