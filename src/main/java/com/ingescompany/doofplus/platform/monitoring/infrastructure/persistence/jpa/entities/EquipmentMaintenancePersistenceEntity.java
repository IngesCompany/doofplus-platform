package com.ingescompany.doofplus.platform.monitoring.infrastructure.persistence.jpa.entities;

import com.ingescompany.doofplus.platform.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "equipment_maintenances")
public class EquipmentMaintenancePersistenceEntity extends AuditableAbstractPersistenceEntity {

    @Column(nullable = false)
    private Long equipmentId;

    @Column(nullable = false)
    private LocalDate maintenanceDate;

    @Column(nullable = false)
    private String performedBy;

    @Column(nullable = false)
    private String workOrder;

    @Column(nullable = false)
    private LocalDate nextMaintenance;
}
