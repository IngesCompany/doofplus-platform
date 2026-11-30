package com.ingescompany.doofplus.platform.monitoring.application.internal.commandservices;

import com.ingescompany.doofplus.platform.monitoring.domain.model.aggregates.Equipment;
import com.ingescompany.doofplus.platform.monitoring.domain.model.commands.CreateEquipmentCommand;
import com.ingescompany.doofplus.platform.monitoring.domain.model.commands.RecordCalibrationCommand;
import com.ingescompany.doofplus.platform.monitoring.domain.model.entities.EquipmentCalibration;
import com.ingescompany.doofplus.platform.monitoring.domain.model.valueobjects.CalibrationStatus;
import com.ingescompany.doofplus.platform.monitoring.domain.model.valueobjects.EquipmentCode;
import com.ingescompany.doofplus.platform.monitoring.domain.model.valueobjects.Facility;
import com.ingescompany.doofplus.platform.monitoring.domain.repositories.EquipmentCalibrationRepository;
import com.ingescompany.doofplus.platform.monitoring.domain.repositories.EquipmentMaintenanceRepository;
import com.ingescompany.doofplus.platform.monitoring.domain.repositories.EquipmentRepository;
import com.ingescompany.doofplus.platform.monitoring.domain.repositories.SensorRepository;
import com.ingescompany.doofplus.platform.shared.application.result.ApplicationError;
import com.ingescompany.doofplus.platform.shared.application.result.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipmentCommandServiceImplTest {

    @Mock
    private EquipmentRepository equipmentRepository;
    @Mock
    private EquipmentCalibrationRepository calibrationRepository;
    @Mock
    private EquipmentMaintenanceRepository maintenanceRepository;
    @Mock
    private SensorRepository sensorRepository;

    private EquipmentCommandServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new EquipmentCommandServiceImpl(
                equipmentRepository,
                calibrationRepository,
                maintenanceRepository,
                sensorRepository
        );
    }

    @Test
    void recordCalibrationShouldSaveCalibrationAndUpdateEquipmentSummary() {
        var equipment = new Equipment(new CreateEquipmentCommand(
                new EquipmentCode("EQ-204"),
                "Calibration balance",
                "Model 204",
                new Facility("Quality laboratory"),
                CalibrationStatus.FIT,
                "",
                "",
                "",
                "",
                "",
                ""
        ));
        var command = calibrationCommand(1L);
        when(equipmentRepository.findById(1L)).thenReturn(Optional.of(equipment));
        when(calibrationRepository.save(any(EquipmentCalibration.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(equipmentRepository.save(equipment)).thenReturn(equipment);

        var result = service.handle(command);

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.toOptional().orElseThrow().certificate()).isEqualTo("CAL-2026-118");
        assertThat(equipment.getCalibrationDue()).isEqualTo("2027-06-01");
        assertThat(equipment.getCertificate()).isEqualTo("CAL-2026-118");
        verify(calibrationRepository).save(any(EquipmentCalibration.class));
        verify(equipmentRepository).save(equipment);
    }

    @Test
    void recordCalibrationShouldReturnNotFoundWhenEquipmentDoesNotExist() {
        when(equipmentRepository.findById(9999L)).thenReturn(Optional.empty());

        var result = service.handle(calibrationCommand(9999L));

        assertThat(result).isInstanceOf(Result.Failure.class);
        assertThat(error(result).code()).isEqualTo("EQUIPMENT_NOT_FOUND");
        verify(calibrationRepository, never()).save(any());
        verify(equipmentRepository, never()).save(any());
    }

    private static RecordCalibrationCommand calibrationCommand(Long equipmentId) {
        return new RecordCalibrationCommand(
                equipmentId,
                LocalDate.parse("2026-12-01"),
                "CAL-2026-118",
                "Metrología Andina",
                LocalDate.parse("2027-06-01")
        );
    }

    private static ApplicationError error(Result<EquipmentCalibration, ApplicationError> result) {
        return ((Result.Failure<EquipmentCalibration, ApplicationError>) result).error();
    }
}
