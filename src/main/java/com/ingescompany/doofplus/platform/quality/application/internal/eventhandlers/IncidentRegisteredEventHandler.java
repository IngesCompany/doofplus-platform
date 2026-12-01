package com.ingescompany.doofplus.platform.quality.application.internal.eventhandlers;

import com.ingescompany.doofplus.platform.manufacturing.domain.model.events.IncidentRegisteredEvent;
import com.ingescompany.doofplus.platform.quality.application.commandservices.DeviationCommandService;
import com.ingescompany.doofplus.platform.quality.domain.model.commands.CreateDeviationCommand;
import com.ingescompany.doofplus.platform.quality.domain.model.valueobjects.Classification;
import com.ingescompany.doofplus.platform.quality.domain.model.valueobjects.DeviationStatus;
import com.ingescompany.doofplus.platform.shared.application.result.ApplicationError;
import com.ingescompany.doofplus.platform.shared.application.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

/**
 * Opens a deviation linked to the batch when Manufacturing registers an incident (US56).
 */
@Slf4j
@Service
public class IncidentRegisteredEventHandler {

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyMMddHHmmss");
    /** deviations.code has 30 characters: "DEV-" + batch + "-" + 12 digits. */
    private static final int MAX_BATCH_CHARS = 13;

    private final DeviationCommandService deviationCommandService;

    public IncidentRegisteredEventHandler(DeviationCommandService deviationCommandService) {
        this.deviationCommandService = deviationCommandService;
    }

    /**
     * @param event the incident registered on a production batch
     */
    @EventListener
    public void on(IncidentRegisteredEvent event) {
        try {
            var classification = toClassification(event.severity());
            var batch = event.batchNumber();
            var shortBatch = batch.length() > MAX_BATCH_CHARS ? batch.substring(0, MAX_BATCH_CHARS) : batch;
            var command = new CreateDeviationCommand(
                    "DEV-" + shortBatch + "-" + event.recordedAt().format(STAMP),
                    "Incident on batch " + batch,
                    batch,
                    event.productionOrderCode(),
                    event.description(),
                    classification,
                    null,               // containment: QA completes it
                    null, null, null,   // severity, likelihood, detectability: QA completes the RPN
                    DeviationStatus.OPEN,
                    null, null,         // rootCause, capaCode
                    "Production",
                    event.recordedAt(),
                    null,               // owner
                    event.recordedAt().plusDays(classification == Classification.CRITICAL ? 1 : 7));
            var result = deviationCommandService.handle(command);
            if (result instanceof Result.Failure<?, ?> failure) {
                log.warn("Deviation not opened for batch {}: {}", batch, ((ApplicationError) failure.error()).code());
            }
        } catch (RuntimeException e) {
            // Never break the registration of the incident because of the deviation.
            log.error("Deviation not opened for the incident of batch {}: {}", event.batchNumber(), e.getMessage());
        }
    }

    private static Classification toClassification(String severity) {
        try {
            return Classification.valueOf(severity.trim().toUpperCase());
        } catch (RuntimeException e) {
            return Classification.MINOR;
        }
    }
}