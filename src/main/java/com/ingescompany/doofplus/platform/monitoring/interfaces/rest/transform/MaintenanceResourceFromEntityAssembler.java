package com.ingescompany.doofplus.platform.monitoring.interfaces.rest.transform;

import com.ingescompany.doofplus.platform.monitoring.domain.model.entities.EquipmentMaintenance;
import com.ingescompany.doofplus.platform.monitoring.interfaces.rest.resources.MaintenanceResource;

public final class MaintenanceResourceFromEntityAssembler {

    private MaintenanceResourceFromEntityAssembler() {
    }

    public static MaintenanceResource toResourceFromEntity(EquipmentMaintenance entity) {
        if (entity == null) return null;
        return new MaintenanceResource(
                entity.id(),
                entity.equipmentId(),
                entity.maintenanceDate(),
                entity.performedBy(),
                entity.workOrder(),
                entity.nextMaintenance()
        );
    }
}
