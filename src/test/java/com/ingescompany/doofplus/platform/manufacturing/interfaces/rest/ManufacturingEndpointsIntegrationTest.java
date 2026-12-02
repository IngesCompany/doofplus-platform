package com.ingescompany.doofplus.platform.manufacturing.interfaces.rest;

import com.ingescompany.doofplus.platform.iam.infrastructure.tokens.jwt.BearerTokenService;
import com.jayway.jsonpath.JsonPath;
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
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.ThreadLocalRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests of the endpoints of Manufacturing &amp; Batch Management (T225): products, master formulas,
 * production orders, production batches and raw material lots, through the API with a JWT, against the database of
 * the dev profile. Every test runs in a transaction that is rolled back and uses random codes, so the database keeps
 * no record.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class ManufacturingEndpointsIntegrationTest {

    private static final String TEST_USERNAME = "manufacturing-tests@example.com";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private BearerTokenService tokenService;
    @MockitoBean(name = "defaultUserDetailsService")
    private UserDetailsService userDetailsService;

    private String bearerToken;
    private String suffix;
    private Long approvedFormulaId;

    @BeforeEach
    void setUp() {
        when(userDetailsService.loadUserByUsername(TEST_USERNAME))
                .thenReturn(User.withUsername(TEST_USERNAME).password("unused").roles("USER").build());
        bearerToken = "Bearer " + tokenService.generateToken(TEST_USERNAME);
        suffix = String.valueOf(ThreadLocalRandom.current().nextInt(10_000, 99_999));
    }

    // ------------------------------------------------------------------ helpers

    private ResultActions send(MockHttpServletRequestBuilder request, String body) throws Exception {
        request.header("Authorization", bearerToken).header("Accept-Language", "en");
        if (body != null) {
            request.contentType(APPLICATION_JSON).content(body);
        }
        return mockMvc.perform(request);
    }

    private static String json(ResultActions result) throws Exception {
        return result.andReturn().getResponse().getContentAsString();
    }

    private static Long id(ResultActions result) throws Exception {
        return ((Number) JsonPath.read(json(result), "$.id")).longValue();
    }

    /**
     * Status of a resource in kebab case, so that RELEASE_REQUESTED and release-requested compare equal.
     */
    private static String statusOf(ResultActions result) throws Exception {
        return JsonPath.<String>read(json(result), "$.status").toLowerCase().replace('_', '-');
    }

    private String productCode() {
        return "IT" + suffix;
    }

    private void createProduct() throws Exception {
        send(post("/api/v1/products"),
                "{\"code\": \"%s\", \"name\": \"Integration test tablet\", \"dosageForm\": \"Tablet\"}".formatted(productCode()))
                .andExpect(status().isCreated());
    }

    private Long approvedFormula() throws Exception {
        createProduct();
        var formula = send(post("/api/v1/master-formulas"), ("{\"productCode\": \"%s\", \"version\": \"v1.0\", "
                + "\"batchSize\": 1000, \"items\": [{\"kind\": \"component\", \"name\": \"Paracetamol (API)\", "
                + "\"role\": \"Active ingredient\", \"target\": \"60.0 kg\", \"tolerance\": \"0.5 percent\", "
                + "\"control\": \"RM-%s\"}]}").formatted(productCode(), suffix))
                .andExpect(status().isCreated());
        var formulaId = id(formula);
        send(post("/api/v1/master-formulas/" + formulaId + "/approvals"), "{\"approvedBy\": \"Lucía Paredes\"}")
                .andExpect(status().isOk());
        return formulaId;
    }

    private Long plannedOrder(String code) throws Exception {
        var order = send(post("/api/v1/production-orders"), ("{\"code\": \"%s\", \"formulaId\": %d, "
                + "\"batchCode\": \"B-%s\", \"plannedQuantity\": 1000, \"line\": \"Line 02\", "
                + "\"plannedStart\": \"2026-12-07T06:00:00Z\", \"plannedEnd\": \"2026-12-07T16:00:00Z\", "
                + "\"operations\": [{\"sequence\": 1, \"name\": \"Dispensing\", \"equipment\": \"RM station\"}]}")
                .formatted(code, approvedFormulaId, code.substring(3)))
                .andExpect(status().isCreated());
        assertThat(statusOf(order)).isEqualTo("planned");
        return id(order);
    }

    private Long batchInProgress(String number) throws Exception {
        approvedFormulaId = approvedFormula();
        var orderId = plannedOrder("PO-" + suffix);
        send(put("/api/v1/production-orders/" + orderId + "/status"), "{\"status\": \"approved\"}")
                .andExpect(status().isOk());
        var batch = send(post("/api/v1/production-batches"), ("{\"batchNumber\": \"%s\", \"productionOrderId\": %d, "
                + "\"plannedQuantityValue\": 1000, \"plannedQuantityUnit\": \"units\", \"line\": \"Line 02\", "
                + "\"owner\": \"Alberto Valle\"}").formatted(number, orderId))
                .andExpect(status().isCreated());
        var batchId = id(batch);
        var started = send(post("/api/v1/production-batches/" + batchId + "/executions"), null).andExpect(status().isOk());
        assertThat(statusOf(started)).isEqualTo("in-progress");
        return batchId;
    }

    private static String lot(String code) {
        return ("{\"code\": \"%s\", \"receiptCode\": \"RCV-%s\", \"material\": \"Paracetamol (API)\", "
                + "\"category\": \"api\", \"supplier\": \"Meridian Ingredients\", \"supplierLot\": \"MI-AC-0911\", "
                + "\"quantity\": \"500 kg\", \"expiryDate\": \"2028-08-31\", \"storageLocation\": \"W-B04\", "
                + "\"certificate\": \"CoA.pdf\"}").formatted(code, code);
    }

    // ------------------------------------------------------------------ tests

    @Test
    void theEndpointsOfManufacturingAskForTheToken() throws Exception {
        for (var path : new String[]{"/api/v1/products", "/api/v1/master-formulas", "/api/v1/production-orders",
                "/api/v1/production-batches", "/api/v1/material-lots"}) {
            mockMvc.perform(get(path)).andExpect(status().isUnauthorized());
        }
    }

    @Test
    void aProductIsCreatedListedAndItsCodeIsUnique() throws Exception {
        createProduct();
        assertThat(json(send(get("/api/v1/products"), null).andExpect(status().isOk()))).contains(productCode());
        send(post("/api/v1/products"),
                "{\"code\": \"%s\", \"name\": \"Duplicated\", \"dosageForm\": \"Tablet\"}".formatted(productCode()))
                .andExpect(status().isConflict());
        send(post("/api/v1/products"),
                "{\"code\": \"IX%s\", \"name\": \"Unknown form\", \"dosageForm\": \"Smoke\"}".formatted(suffix))
                .andExpect(status().isBadRequest());
    }

    @Test
    void anApprovedFormulaLetsAnOrderBePlannedThenRejectedWithItsReasonOrApproved() throws Exception {
        approvedFormulaId = approvedFormula();

        var rejected = plannedOrder("PO-" + suffix);
        send(post("/api/v1/production-orders/" + rejected + "/rejections"), "{\"reason\": \" \"}")
                .andExpect(status().isBadRequest());
        var rejection = send(post("/api/v1/production-orders/" + rejected + "/rejections"),
                "{\"reason\": \"The line is under preventive maintenance\"}").andExpect(status().isOk());
        assertThat(statusOf(rejection)).isEqualTo("rejected");
        assertThat(JsonPath.<String>read(json(rejection), "$.rejectionReason"))
                .isEqualTo("The line is under preventive maintenance");
        send(post("/api/v1/production-orders/" + rejected + "/rejections"), "{\"reason\": \"Again\"}")
                .andExpect(status().isConflict());

        var approved = plannedOrder("PO-" + suffix + "1");
        var approval = send(put("/api/v1/production-orders/" + approved + "/status"), "{\"status\": \"approved\"}")
                .andExpect(status().isOk());
        assertThat(statusOf(approval)).isEqualTo("approved");
        send(get("/api/v1/production-orders/999999999"), null).andExpect(status().isNotFound());
    }

    @Test
    void aBatchGoesFromItsExecutionToTheReleaseForDistribution() throws Exception {
        var batchId = batchInProgress("B-IT" + suffix);
        var path = "/api/v1/production-batches/" + batchId;

        send(patch(path + "/progress"), "{\"progress\": 65}").andExpect(status().isOk());
        var closed = send(post(path + "/closures"),
                "{\"manufacturedQuantityValue\": 990, \"manufacturedQuantityUnit\": \"units\"}").andExpect(status().isOk());
        assertThat(statusOf(closed)).isEqualTo("release-requested");
        var released = send(post(path + "/distribution-releases"), "{\"releasedBy\": \"María México\"}")
                .andExpect(status().isOk());
        assertThat(statusOf(released)).isEqualTo("released");
        send(post(path + "/executions"), null).andExpect(status().isConflict());
        send(get("/api/v1/production-batches/999999999"), null).andExpect(status().isNotFound());
    }

    @Test
    void aCriticalIncidentHoldsTheBatchAndItsOpenDeviationBlocksTheRelease() throws Exception {
        var number = "B-IT" + suffix;
        var batchId = batchInProgress(number);
        var path = "/api/v1/production-batches/" + batchId;

        send(post(path + "/incidents"), "{\"description\": \"Granulator stopped by a seal failure\", \"severity\": \"critical\"}")
                .andExpect(status().is2xxSuccessful());
        assertThat(statusOf(send(get(path), null))).isEqualTo("on-hold");
        assertThat(json(send(get("/api/v1/deviations?batchCode=" + number), null).andExpect(status().isOk())))
                .contains(number);

        send(post(path + "/resumptions"), null).andExpect(status().isOk());
        send(post(path + "/closures"), "{\"manufacturedQuantityValue\": 990, \"manufacturedQuantityUnit\": \"units\"}")
                .andExpect(status().isOk());
        send(post(path + "/distribution-releases"), "{\"releasedBy\": \"María México\"}")
                .andExpect(status().isUnprocessableContent());
        assertThat(statusOf(send(get(path), null))).isEqualTo("release-requested");
    }

    @Test
    void aRawMaterialLotIsInspectedApprovedAndAllocatedOrRejected() throws Exception {
        var approved = id(send(post("/api/v1/material-lots"), lot("RM-IT" + suffix)).andExpect(status().isCreated()));
        var path = "/api/v1/material-lots/" + approved;
        send(post(path + "/inspections"), "{\"packagingVerified\": true, \"identityVerified\": true, "
                + "\"samplingStatus\": \"done\", \"storageLocation\": \"W-B04\"}").andExpect(status().isOk());
        assertThat(statusOf(send(post(path + "/approvals"), null).andExpect(status().isOk()))).isEqualTo("approved");
        send(post(path + "/allocations"), "{\"batchCode\": \"B-IT%s\"}".formatted(suffix)).andExpect(status().isOk());

        var rejected = id(send(post("/api/v1/material-lots"), lot("RM-IX" + suffix)).andExpect(status().isCreated()));
        send(post("/api/v1/material-lots/" + rejected + "/rejections"), null).andExpect(status().isConflict());
        send(post("/api/v1/material-lots/" + rejected + "/inspections"), "{\"packagingVerified\": false, "
                + "\"identityVerified\": true, \"samplingStatus\": \"done\", \"storageLocation\": \"W-Q01\"}")
                .andExpect(status().isOk());
        var rejection = send(post("/api/v1/material-lots/" + rejected + "/rejections"), null).andExpect(status().isOk());
        assertThat(statusOf(rejection)).isEqualTo("rejected");
        send(post("/api/v1/material-lots/" + rejected + "/approvals"), null).andExpect(status().isConflict());
    }
}
