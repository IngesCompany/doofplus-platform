package com.ingescompany.doofplus.platform.monitoring.infrastructure.persistence.jpa.assemblers;

import com.ingescompany.doofplus.platform.monitoring.domain.model.entities.EquipmentMaintenance;
import com.ingescompany.doofplus.platform.monitoring.infrastructure.persistence.jpa.entities.EquipmentMaintenancePersistenceEntity;

public final class EquipmentMaintenancePersistenceAssembler {

    private EquipmentMaintenancePersistenceAssembler() {
    }

    public static EquipmentMaintenance toDomainFromPersistence(EquipmentMaintenancePersistenceEntity entity) {
        if (entity == null) return null;
        return new EquipmentMaintenance(
                entity.getId(),
                entity.getEquipmentId(),
                entity.getMaintenanceDate(),
                entity.getPerformedBy(),
                entity.getWorkOrder(),
                entity.getNextMaintenance()
        );
    }

    public static EquipmentMaintenancePersistenceEntity toPersistenceFromDomain(EquipmentMaintenance domain) {
        if (domain == null) return null;
        var entity = new EquipmentMaintenancePersistenceEntity();
        entity.setId(domain.id());
        entity.setEquipmentId(domain.equipmentId());
        entity.setMaintenanceDate(domain.maintenanceDate());
        entity.setPerformedBy(domain.performedBy());
        entity.setWorkOrder(domain.workOrder());
        entity.setNextMaintenance(domain.nextMaintenance());
        return entity;
    }
}
