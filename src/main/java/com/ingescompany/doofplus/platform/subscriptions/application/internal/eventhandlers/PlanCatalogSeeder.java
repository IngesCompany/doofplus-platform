package com.ingescompany.doofplus.platform.subscriptions.application.internal.eventhandlers;

import com.ingescompany.doofplus.platform.subscriptions.application.commandservices.PlanCommandService;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.commands.CreatePlanCommand;
import com.ingescompany.doofplus.platform.subscriptions.domain.repositories.PlanRepository;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.valueobjects.Money;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.valueobjects.PlanKey;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * Loads the fixed plan catalog of DoofPlus when the platform starts (US03, US51).
 * Standard Lab costs US$199 a month or US$1,990 a year, with up to 10 users and 5 IoT devices;
 * Enterprise costs US$599 a month or US$5,990 a year, with unlimited users and devices (0 means unlimited).
 * A plan that already exists is left as it is.
 */
@Slf4j
@Service
public class PlanCatalogSeeder {
    private static final String CURRENCY = "USD";

    private final PlanCommandService planCommandService;
    private final PlanRepository planRepository;

    public PlanCatalogSeeder(PlanCommandService planCommandService, PlanRepository planRepository) {
        this.planCommandService = planCommandService;
        this.planRepository = planRepository;
    }

    /**
     * Creates the plans of the catalog that do not exist yet.
     *
     * @param event the event published when the application is ready
     */
    @EventListener
    public void on(ApplicationReadyEvent event) {
        for (var plan : catalog()) {
            if (planRepository.existsByPlanKey(plan.planKey())) continue;
            planCommandService.handle(plan);
            log.info("Plan of the catalog created: {}", plan.planKey().value());
        }
    }

    private static List<CreatePlanCommand> catalog() {
        return List.of(
                new CreatePlanCommand(new PlanKey("standard-lab"), "Standard Lab",
                        usd("199.00"), usd("1990.00"), 10, 5),
                new CreatePlanCommand(new PlanKey("enterprise"), "Enterprise",
                        usd("599.00"), usd("5990.00"), 0, 0));
    }

    private static Money usd(String amount) {
        return new Money(new BigDecimal(amount), CURRENCY);
    }
}
