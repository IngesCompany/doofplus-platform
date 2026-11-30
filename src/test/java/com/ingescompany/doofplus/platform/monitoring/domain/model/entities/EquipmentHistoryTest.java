package com.ingescompany.doofplus.platform.monitoring.domain.model.entities;

import com.ingescompany.doofplus.platform.monitoring.domain.model.aggregates.Equipment;
import com.ingescompany.doofplus.platform.monitoring.domain.model.valueobjects.CalibrationStatus;
import com.ingescompany.doofplus.platform.monitoring.domain.model.valueobjects.EquipmentCode;
import com.ingescompany.doofplus.platform.monitoring.domain.model.valueobjects.Facility;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EquipmentHistoryTest {

    @Test
    void calibrationRequiresDueDateAfterCalibrationDate() {
        assertThatThrownBy(() -> new EquipmentCalibration(
                null, 1L, LocalDate.parse("2026-12-01"), "CAL-1", "Metrology", LocalDate.parse("2026-12-01")
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("monitoring.calibration.error.due.invalid");
    }

    @Test
    void maintenanceRequiresNextMaintenanceAfterMaintenanceDate() {
        assertThatThrownBy(() -> new EquipmentMaintenance(
                null, 1L, LocalDate.parse("2026-12-01"), "Technician", "WO-1", LocalDate.parse("2026-11-30")
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("monitoring.maintenance.error.nextMaintenance.invalid");
    }

    @Test
    void maintenanceIsOverdueOnlyWhenItsDateIsBeforeToday() {
        var dueYesterday = equipment("2026-11-29");
        var dueToday = equipment("2026-11-30");
        var noMaintenanceDate = equipment("");

        assertThat(dueYesterday.isMaintenanceOverdue(LocalDate.parse("2026-11-30"))).isTrue();
        assertThat(dueToday.isMaintenanceOverdue(LocalDate.parse("2026-11-30"))).isFalse();
        assertThat(noMaintenanceDate.isMaintenanceOverdue(LocalDate.parse("2026-11-30"))).isFalse();
    }

    private Equipment equipment(String nextMaintenance) {
        return Equipment.reconstitute(
                1L,
                new EquipmentCode("EQ-1"),
                "Equipment",
                "Model",
                new Facility("Lab"),
                CalibrationStatus.FIT,
                "",
                "",
                nextMaintenance,
                "",
                "",
                ""
        );
    }
}
