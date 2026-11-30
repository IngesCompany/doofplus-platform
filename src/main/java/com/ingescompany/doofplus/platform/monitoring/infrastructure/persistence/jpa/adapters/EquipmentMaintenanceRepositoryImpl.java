package com.ingescompany.doofplus.platform.monitoring.infrastructure.persistence.jpa.adapters;

import com.ingescompany.doofplus.platform.monitoring.domain.model.entities.EquipmentMaintenance;
import com.ingescompany.doofplus.platform.monitoring.domain.repositories.EquipmentMaintenanceRepository;
import com.ingescompany.doofplus.platform.monitoring.infrastructure.persistence.jpa.assemblers.EquipmentMaintenancePersistenceAssembler;
import com.ingescompany.doofplus.platform.monitoring.infrastructure.persistence.jpa.repositories.EquipmentMaintenancePersistenceRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class EquipmentMaintenanceRepositoryImpl implements EquipmentMaintenanceRepository {

    private final EquipmentMaintenancePersistenceRepository persistenceRepository;

    public EquipmentMaintenanceRepositoryImpl(EquipmentMaintenancePersistenceRepository persistenceRepository) {
        this.persistenceRepository = persistenceRepository;
    }

    @Override
    public EquipmentMaintenance save(EquipmentMaintenance maintenance) {
        var entity = EquipmentMaintenancePersistenceAssembler.toPersistenceFromDomain(maintenance);
        return EquipmentMaintenancePersistenceAssembler.toDomainFromPersistence(persistenceRepository.save(entity));
    }

    @Override
    public List<EquipmentMaintenance> findAllByEquipmentId(Long equipmentId) {
        return persistenceRepository.findAllByEquipmentIdOrderByMaintenanceDateDesc(equipmentId).stream()
                .map(EquipmentMaintenancePersistenceAssembler::toDomainFromPersistence)
                .toList();
    }
}
