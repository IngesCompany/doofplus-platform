package com.ingescompany.doofplus.platform.subscriptions.interfaces.rest;

import com.ingescompany.doofplus.platform.iam.infrastructure.tokens.jwt.BearerTokenService;
import com.ingescompany.doofplus.platform.subscriptions.application.internal.outboundservices.acl.ExternalIamService;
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

import static org.hamcrest.Matchers.hasItems;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests the subscription endpoints through HTTP: the plan catalog, the registration of an unknown organization and
 * the access of the administrator of the laboratory.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class SubscriptionsControllerIntegrationTest {

    private static final String ADMINISTRATOR = "subscriptions-admin@example.com";
    private static final String QA_SPECIALIST = "subscriptions-qa@example.com";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private BearerTokenService tokenService;
    @MockitoBean(name = "defaultUserDetailsService")
    private UserDetailsService userDetailsService;
    @MockitoBean
    private ExternalIamService externalIamService;

    @BeforeEach
    void setUp() {
        when(userDetailsService.loadUserByUsername(ADMINISTRATOR))
                .thenReturn(User.withUsername(ADMINISTRATOR).password("unused").roles("ADMINISTRATOR").build());
        when(userDetailsService.loadUserByUsername(QA_SPECIALIST))
                .thenReturn(User.withUsername(QA_SPECIALIST).password("unused").roles("QA_SPECIALIST").build());
        when(externalIamService.fetchOrganizationIdByEmail(ADMINISTRATOR)).thenReturn(1L);
        when(externalIamService.fetchOrganizationIdByEmail(QA_SPECIALIST)).thenReturn(1L);
    }

    private String bearer(String username) {
        return "Bearer " + tokenService.generateToken(username);
    }

    @Test
    void thePlanCatalogIsLoadedWhenThePlatformStarts() throws Exception {
        mockMvc.perform(get("/api/v1/plans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].planKey", hasItems("standard-lab", "enterprise")));
    }

    @Test
    void subscribingAnOrganizationThatDoesNotExistAnswersNotFound() throws Exception {
        var plans = mockMvc.perform(get("/api/v1/plans")).andReturn().getResponse().getContentAsString();
        var planId = plans.replaceAll("(?s).*?\"id\":(\\d+),\"planKey\":\"standard-lab\".*", "$1");

        mockMvc.perform(post("/api/v1/subscriptions").contentType(APPLICATION_JSON)
                        .content("{\"organizationId\":999999999,\"planId\":" + planId + ",\"billingCycle\":\"MONTHLY\",\"cardBrand\":\"VISA\",\"cardLast4\":\"4242\",\"cardExpiry\":\"12/2030\",\"billingEmail\":\"billing@example.com\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("ORGANIZATION_NOT_FOUND"));
    }

    @Test
    void theAdministratorReadsTheSubscriptionsOfHisLaboratory() throws Exception {
        mockMvc.perform(get("/api/v1/subscriptions").param("organizationId", "1")
                        .header("Authorization", bearer(ADMINISTRATOR)))
                .andExpect(status().isOk());
    }

    @Test
    void theAdministratorCannotReadTheSubscriptionsOfAnotherLaboratory() throws Exception {
        mockMvc.perform(get("/api/v1/subscriptions").param("organizationId", "2")
                        .header("Authorization", bearer(ADMINISTRATOR)))
                .andExpect(status().isForbidden());
    }

    @Test
    void aUserWhoIsNotAdministratorCannotReadTheSubscriptions() throws Exception {
        mockMvc.perform(get("/api/v1/subscriptions").param("organizationId", "1")
                        .header("Authorization", bearer(QA_SPECIALIST)))
                .andExpect(status().isForbidden());
    }

    @Test
    void theActivationAndRenewalEndpointsNoLongerExist() throws Exception {
        mockMvc.perform(post("/api/v1/subscriptions/1/activations").header("Authorization", bearer(ADMINISTRATOR)))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/v1/subscriptions/1/renewals").header("Authorization", bearer(ADMINISTRATOR)))
                .andExpect(status().isNotFound());
    }
}
