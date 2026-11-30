package com.ingescompany.doofplus.platform.monitoring.interfaces.rest;

import com.ingescompany.doofplus.platform.iam.infrastructure.tokens.jwt.BearerTokenService;
import com.ingescompany.doofplus.platform.monitoring.domain.model.valueobjects.CalibrationStatus;
import com.ingescompany.doofplus.platform.monitoring.domain.model.valueobjects.EquipmentCode;
import com.ingescompany.doofplus.platform.monitoring.domain.model.valueobjects.Facility;
import com.ingescompany.doofplus.platform.monitoring.infrastructure.persistence.jpa.entities.EquipmentPersistenceEntity;
import com.ingescompany.doofplus.platform.monitoring.infrastructure.persistence.jpa.repositories.EquipmentPersistenceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class EquipmentControllerIntegrationTest {

    private static final String TEST_USERNAME = "monitoring-tests@example.com";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private BearerTokenService tokenService;
    @Autowired
    private EquipmentPersistenceRepository equipmentRepository;
    @MockitoBean(name = "defaultUserDetailsService")
    private UserDetailsService userDetailsService;

    private Long equipmentId;
    private String bearerToken;

    @BeforeEach
    void setUp() {
        when(userDetailsService.loadUserByUsername(TEST_USERNAME))
                .thenReturn(User.withUsername(TEST_USERNAME).password("unused").roles("USER").build());
        bearerToken = "Bearer " + tokenService.generateToken(TEST_USERNAME);

        var equipment = new EquipmentPersistenceEntity();
        equipment.setCode(new EquipmentCode("TEST-" + UUID.randomUUID()));
        equipment.setName("Monitoring test equipment");
        equipment.setModel("Test model");
        equipment.setLocation(new Facility("Test laboratory"));
        equipment.setCalibrationStatus(CalibrationStatus.FIT);
        equipment.setCalibrationDue("");
        equipment.setCertificate("");
        equipment.setNextMaintenance("");
        equipment.setMaintenanceOwner("");
        equipment.setWorkOrder("");
        equipment.setHealthNote("");
        equipmentId = equipmentRepository.saveAndFlush(equipment).getId();
    }

    @Test
    void equipmentListWithoutTokenAnswersUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/equipment"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void calibrationCanBeRecordedAndListedForExistingEquipment() throws Exception {
        var calibration = """
                {
                  "calibrationDate": "2026-12-01",
                  "certificate": "CAL-2026-118",
                  "performedBy": "Metrologia Andina",
                  "calibrationDue": "2027-06-01"
                }
                """;

        mockMvc.perform(post("/api/v1/equipment/{equipmentId}/calibrations", equipmentId)
                        .header("Authorization", bearerToken)
                        .contentType(APPLICATION_JSON)
                        .content(calibration))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.certificate").value("CAL-2026-118"))
                .andExpect(jsonPath("$.equipmentId").value(equipmentId));

        mockMvc.perform(get("/api/v1/equipment/{equipmentId}/calibrations", equipmentId)
                        .header("Authorization", bearerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].certificate").value("CAL-2026-118"));
    }

    @Test
    void calibrationForUnknownEquipmentAnswersNotFound() throws Exception {
        var calibration = """
                {
                  "calibrationDate": "2026-12-01",
                  "certificate": "CAL-2026-119",
                  "performedBy": "Metrologia Andina",
                  "calibrationDue": "2027-06-01"
                }
                """;

        mockMvc.perform(post("/api/v1/equipment/{equipmentId}/calibrations", 9999L)
                        .header("Authorization", bearerToken)
                        .contentType(APPLICATION_JSON)
                        .content(calibration))
                .andExpect(status().isNotFound());
    }

    @Test
    void telemetryWithInvalidApiKeyAnswersUnauthorized() throws Exception {
        mockMvc.perform(post("/api/v1/telemetry")
                        .header("X-Api-Key", "invalid-monitoring-test-key")
                        .contentType(APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }
}
