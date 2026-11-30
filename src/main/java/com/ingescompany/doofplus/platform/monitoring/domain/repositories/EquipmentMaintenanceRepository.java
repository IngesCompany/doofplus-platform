package com.ingescompany.doofplus.platform.monitoring.domain.repositories;

import com.ingescompany.doofplus.platform.monitoring.domain.model.entities.EquipmentMaintenance;

import java.util.List;

public interface EquipmentMaintenanceRepository {
    EquipmentMaintenance save(EquipmentMaintenance maintenance);
    List<EquipmentMaintenance> findAllByEquipmentId(Long equipmentId);
}
