
package com.ingescompany.doofplus.platform.quality.application.internal.commandservices;

import com.ingescompany.doofplus.platform.quality.domain.model.aggregates.Deviation;
import com.ingescompany.doofplus.platform.quality.domain.model.commands.UpdateDeviationCommand;
import com.ingescompany.doofplus.platform.quality.domain.model.valueobjects.Classification;
import com.ingescompany.doofplus.platform.quality.domain.model.valueobjects.DeviationStatus;
import com.ingescompany.doofplus.platform.quality.domain.repositories.IDeviationRepository;
import com.ingescompany.doofplus.platform.shared.application.result.ApplicationError;
import com.ingescompany.doofplus.platform.shared.application.result.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeviationCommandServiceImplTest {

    @Mock
    private IDeviationRepository repository;

    private DeviationCommandServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new DeviationCommandServiceImpl(repository);
    }

    private static ApplicationError error(Result<Deviation, ApplicationError> result) {
        return ((Result.Failure<Deviation, ApplicationError>) result).error();
    }

    @Test
    void updateShouldReturnBusinessRuleViolationWhenClosingWithoutRootCause() {
        var deviation = Deviation.reconstitute(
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
                "",
                "",
                "Tester",
                null,
                "Owner",
                null
        );

        var command = new UpdateDeviationCommand(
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
                "",
                "",
                "Tester",
                null,
                "Owner",
                null
        );

        when(repository.findById(1L)).thenReturn(Optional.of(deviation));

        var result = service.handle(command);

        assertThat(result.isFailure()).isTrue();
        assertThat(error(result).code()).isEqualTo("BUSINESS_RULE_VIOLATION");
        assertThat(error(result).details())
                .isEqualTo("quality.deviation.error.closure.rootCauseRequired");

        verify(repository, never()).save(any());
    }
}
