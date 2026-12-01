
package com.ingescompany.doofplus.platform.quality.domain;

import com.ingescompany.doofplus.platform.quality.domain.model.aggregates.Deviation;
import com.ingescompany.doofplus.platform.quality.domain.model.commands.CreateDeviationCommand;
import com.ingescompany.doofplus.platform.quality.domain.model.commands.UpdateDeviationCommand;
import com.ingescompany.doofplus.platform.quality.domain.model.valueobjects.Classification;
import com.ingescompany.doofplus.platform.quality.domain.model.valueobjects.DeviationStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DeviationTest {

    @Test
    void shouldNotCloseDeviationWithoutRootCause() {
        CreateDeviationCommand command = createCommand(
                Classification.MINOR,
                DeviationStatus.CLOSED,
                "",
                ""
        );

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> new Deviation(command)
        );

        assertEquals(
                "quality.deviation.error.closure.rootCauseRequired",
                exception.getMessage()
        );
    }

    @Test
    void shouldNotCloseMajorDeviationWithoutCapa() {
        CreateDeviationCommand command = createCommand(
                Classification.MAJOR,
                DeviationStatus.CLOSED,
                "Root cause identified",
                ""
        );

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> new Deviation(command)
        );

        assertEquals(
                "quality.deviation.error.closure.capaRequired",
                exception.getMessage()
        );
    }

    @Test
    void shouldCloseMinorDeviationWithRootCause() {
        CreateDeviationCommand command = createCommand(
                Classification.MINOR,
                DeviationStatus.CLOSED,
                "Root cause identified",
                ""
        );

        Deviation deviation = new Deviation(command);

        assertEquals(DeviationStatus.CLOSED, deviation.getStatus());
        assertEquals("Root cause identified", deviation.getRootCause());
    }

    @Test
    void shouldNotReopenClosedDeviation() {
        Deviation deviation = Deviation.reconstitute(
                1L,
                "DEV-001",
                "Test deviation",
                "LOT-001",
                "ORD-001",
                "Test summary",
                Classification.MINOR,
                "",
                1,
                1,
                1,
                DeviationStatus.CLOSED,
                "Root cause identified",
                "",
                "Tester",
                null,
                "Owner",
                null
        );

        UpdateDeviationCommand command = new UpdateDeviationCommand(
                1L,
                "DEV-001",
                "Test deviation",
                "LOT-001",
                "ORD-001",
                "Test summary",
                Classification.MINOR,
                "",
                1,
                1,
                1,
                DeviationStatus.OPEN,
                "Root cause identified",
                "",
                "Tester",
                null,
                "Owner",
                null
        );

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> deviation.update(command)
        );

        assertEquals(
                "quality.deviation.error.closed",
                exception.getMessage()
        );
    }

    private CreateDeviationCommand createCommand(
            Classification classification,
            DeviationStatus status,
            String rootCause,
            String capaCode
    ) {
        return new CreateDeviationCommand(
                "DEV-001",
                "Test deviation",
                "LOT-001",
                "ORD-001",
                "Test summary",
                classification,
                "",
                1,
                1,
                1,
                status,
                rootCause,
                capaCode,
                "Tester",
                null,
                "Owner",
                null
        );
    }
}
