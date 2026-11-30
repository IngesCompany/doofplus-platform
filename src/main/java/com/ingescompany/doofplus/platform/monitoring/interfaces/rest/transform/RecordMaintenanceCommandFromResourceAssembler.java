package com.ingescompany.doofplus.platform.monitoring.interfaces.rest.transform;

import com.ingescompany.doofplus.platform.monitoring.domain.model.commands.RecordMaintenanceCommand;
import com.ingescompany.doofplus.platform.monitoring.interfaces.rest.resources.RecordMaintenanceResource;

public final class RecordMaintenanceCommandFromResourceAssembler {

    private RecordMaintenanceCommandFromResourceAssembler() {
    }

    public static RecordMaintenanceCommand toCommandFromResource(Long equipmentId, RecordMaintenanceResource resource) {
        if (resource == null) return null;
        return new RecordMaintenanceCommand(
                equipmentId,
                resource.maintenanceDate(),
                resource.performedBy(),
                resource.workOrder(),
                resource.nextMaintenance()
        );
    }
}
