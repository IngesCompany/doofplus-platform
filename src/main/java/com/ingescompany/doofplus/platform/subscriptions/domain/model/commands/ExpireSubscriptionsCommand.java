package com.ingescompany.doofplus.platform.subscriptions.domain.model.commands;

import java.time.LocalDate;

/**
 * Command to expire the active or cancelled subscriptions whose paid period has ended (US53).
 *
 * @param today the current date
 */
public record ExpireSubscriptionsCommand(LocalDate today) {
    public ExpireSubscriptionsCommand {
        if (today == null) {
            throw new IllegalArgumentException("today must not be null");
        }
    }
}
