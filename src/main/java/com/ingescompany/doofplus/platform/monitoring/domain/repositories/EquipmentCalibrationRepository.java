package com.ingescompany.doofplus.platform.monitoring.domain.repositories;

import com.ingescompany.doofplus.platform.monitoring.domain.model.entities.EquipmentCalibration;

import java.util.List;

public interface EquipmentCalibrationRepository {
    EquipmentCalibration save(EquipmentCalibration calibration);
    List<EquipmentCalibration> findAllByEquipmentId(Long equipmentId);
}
