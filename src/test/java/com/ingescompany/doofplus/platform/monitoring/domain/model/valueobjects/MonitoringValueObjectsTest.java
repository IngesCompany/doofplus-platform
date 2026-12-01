package com.ingescompany.doofplus.platform.monitoring.domain.model.valueobjects;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MonitoringValueObjectsTest {

    @Test
    void equipmentCodeAcceptsAValidValueAndRejectsBlankValues() {
        assertThat(new EquipmentCode("EQ-204").value()).isEqualTo("EQ-204");
        assertThatThrownBy(() -> new EquipmentCode(""))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void sensorCodeAcceptsAValidValueAndRejectsBlankValues() {
        assertThat(new SensorCode("TEMP-204").value()).isEqualTo("TEMP-204");
        assertThatThrownBy(() -> new SensorCode(""))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void alertCodeAcceptsAValidValueAndRejectsBlankValues() {
        assertThat(new AlertCode("ALT-202612011200-TEMP-204").value())
                .isEqualTo("ALT-202612011200-TEMP-204");
        assertThatThrownBy(() -> new AlertCode(""))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
