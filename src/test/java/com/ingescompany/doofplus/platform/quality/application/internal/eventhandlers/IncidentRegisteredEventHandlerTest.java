package com.ingescompany.doofplus.platform.quality.application.internal.eventhandlers;

import com.ingescompany.doofplus.platform.manufacturing.domain.model.events.IncidentRegisteredEvent;
import com.ingescompany.doofplus.platform.quality.application.commandservices.DeviationCommandService;
import com.ingescompany.doofplus.platform.quality.application.internal.eventhandlers.IncidentRegisteredEventHandler;
import com.ingescompany.doofplus.platform.quality.domain.model.commands.CreateDeviationCommand;
import com.ingescompany.doofplus.platform.quality.domain.model.valueobjects.Classification;
import com.ingescompany.doofplus.platform.quality.domain.model.valueobjects.DeviationStatus;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatCode;
import static org.mockito.Mockito.*;

class IncidentRegisteredEventHandlerTest {

    private final DeviationCommandService service = mock(DeviationCommandService.class);
    private final IncidentRegisteredEventHandler handler = new IncidentRegisteredEventHandler(service);

    // Adjust the constructor to the record that Rodolfo publishes.
    private static IncidentRegisteredEvent event(String batch, String severity) {
        return new IncidentRegisteredEvent(batch, "PO-26041", "Seal failure", severity,
                LocalDateTime.of(2026, 11, 30, 10, 0));
    }

    @Test
    void aMajorIncidentOpensAnOpenMajorDeviationOfTheBatch() {
        handler.on(event("LOT-001", "MAJOR"));

        var captor = ArgumentCaptor.forClass(CreateDeviationCommand.class);
        verify(service).handle(captor.capture());
        var command = captor.getValue();
        assertThat(command.batchCode()).isEqualTo("LOT-001");
        assertThat(command.classification()).isEqualTo(Classification.MAJOR);
        assertThat(command.status()).isEqualTo(DeviationStatus.OPEN);
        assertThat(command.code()).isEqualTo("DEV-LOT-001-261130100000");
        assertThat(command.dueAt()).isEqualTo(LocalDateTime.of(2026, 12, 7, 10, 0));
    }

    @Test
    void aCriticalIncidentDueTheNextDayAndTheCodeFitsTheColumn() {
        handler.on(event("B".repeat(30), "CRITICAL"));

        var captor = ArgumentCaptor.forClass(CreateDeviationCommand.class);
        verify(service).handle(captor.capture());
        assertThat(captor.getValue().code()).hasSizeLessThanOrEqualTo(30);
        assertThat(captor.getValue().dueAt()).isEqualTo(LocalDateTime.of(2026, 12, 1, 10, 0));
    }

    @Test
    void aMinorIncidentOpensAnOpenMinorDeviationWithSevenDaysDueDate() {
        handler.on(event("LOT-002", "MINOR"));

        var captor = ArgumentCaptor.forClass(CreateDeviationCommand.class);
        verify(service).handle(captor.capture());

        var command = captor.getValue();

        assertThat(command.batchCode()).isEqualTo("LOT-002");
        assertThat(command.classification()).isEqualTo(Classification.MINOR);
        assertThat(command.status()).isEqualTo(DeviationStatus.OPEN);
        assertThat(command.code()).isEqualTo("DEV-LOT-002-261130100000");
        assertThat(command.dueAt())
                .isEqualTo(LocalDateTime.of(2026, 12, 7, 10, 0));
    }

    @Test
    void aFailureOfTheServiceDoesNotBreakTheIncident() {
        when(service.handle(any(CreateDeviationCommand.class))).thenThrow(new IllegalStateException("db down"));

        assertThatCode(() -> handler.on(event("LOT-001", "MINOR"))).doesNotThrowAnyException();
    }
}