package com.ingescompany.doofplus.platform.monitoring.application.internal.commandservices;

import com.ingescompany.doofplus.platform.monitoring.application.commandservices.EquipmentCommandService;
import com.ingescompany.doofplus.platform.monitoring.domain.model.aggregates.Equipment;
import com.ingescompany.doofplus.platform.monitoring.domain.model.commands.CreateEquipmentCommand;
import com.ingescompany.doofplus.platform.monitoring.domain.model.commands.DeleteEquipmentCommand;
import com.ingescompany.doofplus.platform.monitoring.domain.model.commands.RecordCalibrationCommand;
import com.ingescompany.doofplus.platform.monitoring.domain.model.commands.RecordMaintenanceCommand;
import com.ingescompany.doofplus.platform.monitoring.domain.model.commands.UpdateEquipmentCommand;
import com.ingescompany.doofplus.platform.monitoring.domain.model.entities.EquipmentCalibration;
import com.ingescompany.doofplus.platform.monitoring.domain.model.entities.EquipmentMaintenance;
import com.ingescompany.doofplus.platform.monitoring.domain.repositories.EquipmentCalibrationRepository;
import com.ingescompany.doofplus.platform.monitoring.domain.repositories.EquipmentRepository;
import com.ingescompany.doofplus.platform.monitoring.domain.repositories.EquipmentMaintenanceRepository;
import com.ingescompany.doofplus.platform.monitoring.domain.repositories.SensorRepository;
import com.ingescompany.doofplus.platform.shared.application.result.ApplicationError;
import com.ingescompany.doofplus.platform.shared.application.result.Result;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of {@link EquipmentCommandService}.
 */
@Service
@Transactional
public class EquipmentCommandServiceImpl implements EquipmentCommandService {

    private final EquipmentRepository equipmentRepository;
    private final EquipmentCalibrationRepository calibrationRepository;
    private final EquipmentMaintenanceRepository maintenanceRepository;
    private final SensorRepository sensorRepository;

    public EquipmentCommandServiceImpl(
            EquipmentRepository equipmentRepository,
            EquipmentCalibrationRepository calibrationRepository,
            EquipmentMaintenanceRepository maintenanceRepository,
            SensorRepository sensorRepository
    ) {
        this.equipmentRepository = equipmentRepository;
        this.calibrationRepository = calibrationRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.sensorRepository = sensorRepository;
    }

    @Override
    public Result<Equipment, ApplicationError> handle(CreateEquipmentCommand command) {
        if (equipmentRepository.existsByCode(command.code())) {
            return Result.failure(ApplicationError.conflict("Equipment", "Equipment with code " + command.code().value() + " already exists"));
        }
        var equipment = new Equipment(command);
        var savedEquipment = equipmentRepository.save(equipment);
        return Result.success(savedEquipment);
    }

    @Override
    public Result<Equipment, ApplicationError> handle(UpdateEquipmentCommand command) {
        var existingEquipmentOpt = equipmentRepository.findById(command.id());
        if (existingEquipmentOpt.isEmpty()) {
            return Result.failure(ApplicationError.notFound("Equipment", command.id().toString()));
        }
        var equipment = existingEquipmentOpt.get();
        if (command.code() != null && !command.code().equals(equipment.getCode()) && equipmentRepository.existsByCode(command.code())) {
            return Result.failure(ApplicationError.conflict("Equipment", "Equipment with code " + command.code().value() + " already exists"));
        }
        equipment.update(command);
        var updatedEquipment = equipmentRepository.save(equipment);
        return Result.success(updatedEquipment);
    }

    @Override
    public Result<EquipmentCalibration, ApplicationError> handle(RecordCalibrationCommand command) {
        var existingEquipment = equipmentRepository.findById(command.equipmentId());
        if (existingEquipment.isEmpty()) {
            return Result.failure(ApplicationError.notFound("Equipment", String.valueOf(command.equipmentId())));
        }
        try {
            var calibration = new EquipmentCalibration(
                    null,
                    command.equipmentId(),
                    command.calibrationDate(),
                    command.certificate(),
                    command.performedBy(),
                    command.calibrationDue()
            );
            var savedCalibration = calibrationRepository.save(calibration);
            var equipment = existingEquipment.get();
            equipment.recordCalibration(command.calibrationDue().toString(), command.certificate());
            equipmentRepository.save(equipment);
            return Result.success(savedCalibration);
        } catch (IllegalArgumentException e) {
            return Result.failure(ApplicationError.validationError("Calibration", e.getMessage()));
        }
    }

    @Override
    public Result<EquipmentMaintenance, ApplicationError> handle(RecordMaintenanceCommand command) {
        var existingEquipment = equipmentRepository.findById(command.equipmentId());
        if (existingEquipment.isEmpty()) {
            return Result.failure(ApplicationError.notFound("Equipment", String.valueOf(command.equipmentId())));
        }
        try {
            var maintenance = new EquipmentMaintenance(
                    null,
                    command.equipmentId(),
                    command.maintenanceDate(),
                    command.performedBy(),
                    command.workOrder(),
                    command.nextMaintenance()
            );
            var savedMaintenance = maintenanceRepository.save(maintenance);
            var equipment = existingEquipment.get();
            equipment.recordMaintenance(
                    command.nextMaintenance().toString(),
                    command.performedBy(),
                    command.workOrder()
            );
            equipmentRepository.save(equipment);
            return Result.success(savedMaintenance);
        } catch (IllegalArgumentException e) {
            return Result.failure(ApplicationError.validationError("Maintenance", e.getMessage()));
        }
    }

    @Override
    public Result<Equipment, ApplicationError> handle(DeleteEquipmentCommand command) {
        var existingEquipmentOpt = equipmentRepository.findById(command.id());
        if (existingEquipmentOpt.isEmpty()) {
            return Result.failure(ApplicationError.notFound("Equipment", command.id().toString()));
        }
        var equipment = existingEquipmentOpt.get();
        if (sensorRepository.existsAssignedToBatchByEquipmentCode(equipment.getCode().value())) {
            return Result.failure(ApplicationError.conflict("Equipment",
                    "The equipment cannot be removed: one of its sensors is monitoring a production batch"));
        }
        equipmentRepository.deleteById(equipment.getId());
        return Result.success(equipment);
    }
}
