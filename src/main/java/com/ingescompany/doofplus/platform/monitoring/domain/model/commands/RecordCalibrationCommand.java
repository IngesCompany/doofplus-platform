package com.ingescompany.doofplus.platform.monitoring.domain.model.commands;

import java.time.LocalDate;

public record RecordCalibrationCommand(
        Long equipmentId,
        LocalDate calibrationDate,
        String certificate,
        String performedBy,
        LocalDate calibrationDue
)
{ }
