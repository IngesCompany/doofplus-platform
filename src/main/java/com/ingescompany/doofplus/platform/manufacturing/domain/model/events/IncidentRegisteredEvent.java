package com.ingescompany.doofplus.platform.manufacturing.domain.model.events;

import java.time.LocalDateTime;

/**
 * Published when an incident is registered on a production batch, so that Quality can open a deviation linked to the
 * batch (US56).
 *
 * @param batchNumber         the number of the production batch, for example {@code LOT-2026-001}
 * @param productionOrderCode the code of the production order of the batch, or {@code null} when it is not known
 * @param description         the description of the incident
 * @param severity            the severity of the incident: {@code MINOR}, {@code MAJOR} or {@code CRITICAL}
 * @param recordedAt          when the incident was recorded
 */
public record IncidentRegisteredEvent(
        String batchNumber,
        String productionOrderCode,
        String description,
        String severity,
        LocalDateTime recordedAt) {
}
