package com.ingescompany.doofplus.platform.monitoring.application.internal.queryservices;

import com.ingescompany.doofplus.platform.monitoring.application.queryservices.EquipmentQueryService;
import com.ingescompany.doofplus.platform.monitoring.domain.model.aggregates.Equipment;
import com.ingescompany.doofplus.platform.monitoring.domain.model.entities.EquipmentCalibration;
import com.ingescompany.doofplus.platform.monitoring.domain.model.entities.EquipmentMaintenance;
import com.ingescompany.doofplus.platform.monitoring.domain.model.queries.GetAllEquipmentQuery;
import com.ingescompany.doofplus.platform.monitoring.domain.model.queries.GetCalibrationsByEquipmentIdQuery;
import com.ingescompany.doofplus.platform.monitoring.domain.model.queries.GetEquipmentByCodeQuery;
import com.ingescompany.doofplus.platform.monitoring.domain.model.queries.GetEquipmentByIdQuery;
import com.ingescompany.doofplus.platform.monitoring.domain.model.queries.GetMaintenancesByEquipmentIdQuery;
import com.ingescompany.doofplus.platform.monitoring.domain.repositories.EquipmentCalibrationRepository;
import com.ingescompany.doofplus.platform.monitoring.domain.repositories.EquipmentRepository;
import com.ingescompany.doofplus.platform.monitoring.domain.repositories.EquipmentMaintenanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implementation of {@link EquipmentQueryService}.
 */
@Service
@Transactional(readOnly = true)
public class EquipmentQueryServiceImpl implements EquipmentQueryService {

    private final EquipmentRepository equipmentRepository;
    private final EquipmentCalibrationRepository calibrationRepository;
    private final EquipmentMaintenanceRepository maintenanceRepository;

    public EquipmentQueryServiceImpl(
            EquipmentRepository equipmentRepository,
            EquipmentCalibrationRepository calibrationRepository,
            EquipmentMaintenanceRepository maintenanceRepository
    ) {
        this.equipmentRepository = equipmentRepository;
        this.calibrationRepository = calibrationRepository;
        this.maintenanceRepository = maintenanceRepository;
    }

    @Override
    public List<Equipment> handle(GetAllEquipmentQuery query) {
        return equipmentRepository.findAll();
    }

    @Override
    public Optional<Equipment> handle(GetEquipmentByIdQuery query) {
        return equipmentRepository.findById(query.id());
    }

    @Override
    public Optional<Equipment> handle(GetEquipmentByCodeQuery query) {
        return equipmentRepository.findByCode(query.code());
    }

    @Override
    public List<EquipmentCalibration> handle(GetCalibrationsByEquipmentIdQuery query) {
        return calibrationRepository.findAllByEquipmentId(query.equipmentId());
    }

    @Override
    public List<EquipmentMaintenance> handle(GetMaintenancesByEquipmentIdQuery query) {
        return maintenanceRepository.findAllByEquipmentId(query.equipmentId());
    }
}
