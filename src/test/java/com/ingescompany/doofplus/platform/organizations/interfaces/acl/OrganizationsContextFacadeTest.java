package com.ingescompany.doofplus.platform.organizations.interfaces.acl;

import com.ingescompany.doofplus.platform.organizations.application.queryservices.OrganizationQueryService;
import com.ingescompany.doofplus.platform.organizations.domain.model.aggregates.Organization;
import com.ingescompany.doofplus.platform.organizations.domain.model.queries.GetOrganizationByIdQuery;
import com.ingescompany.doofplus.platform.organizations.domain.model.valueobjects.OrganizationStatus;
import com.ingescompany.doofplus.platform.organizations.domain.model.valueobjects.Ruc;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class OrganizationsContextFacadeTest {

    private OrganizationQueryService organizationQueryService;
    private OrganizationsContextFacade facade;

    private static Organization organization(Long id, String legalName) {
        return Organization.reconstitute(id, legalName, new Ruc("20123456789"), "Peru", "Carlos Medina",
                OrganizationStatus.ACTIVE, List.of());
    }

    @BeforeEach
    void setUp() {
        organizationQueryService = mock(OrganizationQueryService.class);
        facade = new OrganizationsContextFacade(organizationQueryService);
    }

    @Test
    void existsOrganizationByIdReturnsTrueWhenOrganizationExists() {
        when(organizationQueryService.handle(new GetOrganizationByIdQuery(1L)))
                .thenReturn(Optional.of(organization(1L, "Laboratorios Andinos")));

        assertThat(facade.existsOrganizationById(1L)).isTrue();
    }

    @Test
    void existsOrganizationByIdReturnsFalseWhenOrganizationDoesNotExist() {
        when(organizationQueryService.handle(new GetOrganizationByIdQuery(99L)))
                .thenReturn(Optional.empty());

        assertThat(facade.existsOrganizationById(99L)).isFalse();
    }

    @Test
    void existsOrganizationByIdReturnsFalseWhenIdIsNullOrNotPositive() {
        assertThat(facade.existsOrganizationById(null)).isFalse();
        assertThat(facade.existsOrganizationById(0L)).isFalse();
        assertThat(facade.existsOrganizationById(-5L)).isFalse();
        verifyNoInteractions(organizationQueryService);
    }

    @Test
    void fetchOrganizationNameByIdReturnsLegalNameWhenOrganizationExists() {
        when(organizationQueryService.handle(new GetOrganizationByIdQuery(1L)))
                .thenReturn(Optional.of(organization(1L, "Laboratorios Andinos")));

        assertThat(facade.fetchOrganizationNameById(1L)).isEqualTo("Laboratorios Andinos");
    }

    @Test
    void fetchOrganizationNameByIdReturnsEmptyWhenOrganizationDoesNotExist() {
        when(organizationQueryService.handle(new GetOrganizationByIdQuery(99L)))
                .thenReturn(Optional.empty());

        assertThat(facade.fetchOrganizationNameById(99L)).isEmpty();
    }

    @Test
    void fetchOrganizationNameByIdReturnsEmptyWhenIdIsNullOrNotPositive() {
        assertThat(facade.fetchOrganizationNameById(null)).isEmpty();
        assertThat(facade.fetchOrganizationNameById(0L)).isEmpty();
        verifyNoInteractions(organizationQueryService);
    }
}