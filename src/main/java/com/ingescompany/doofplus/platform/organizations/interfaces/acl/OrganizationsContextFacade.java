package com.ingescompany.doofplus.platform.organizations.interfaces.acl;

import com.ingescompany.doofplus.platform.organizations.application.queryservices.OrganizationQueryService;
import com.ingescompany.doofplus.platform.organizations.domain.model.aggregates.Organization;
import com.ingescompany.doofplus.platform.organizations.domain.model.queries.GetOrganizationByIdQuery;
import org.springframework.stereotype.Service;

/**
 * Anti-corruption layer of the Organizations bounded context.
 * Other bounded contexts ask through it whether an organization exists, without using its model.
 */
@Service
public class OrganizationsContextFacade {

    private final OrganizationQueryService organizationQueryService;

    public OrganizationsContextFacade(OrganizationQueryService organizationQueryService) {
        this.organizationQueryService = organizationQueryService;
    }

    /**
     * Tells whether an organization exists.
     *
     * @param organizationId the organization id
     * @return true when the organization exists
     */
    public boolean existsOrganizationById(Long organizationId) {
        if (organizationId == null || organizationId <= 0) return false;
        return organizationQueryService.handle(new GetOrganizationByIdQuery(organizationId)).isPresent();
    }

    /**
     * Returns the name of an organization.
     *
     * @param organizationId the organization id
     * @return the name, or an empty text when it does not exist
     */
    public String fetchOrganizationNameById(Long organizationId) {
        if (organizationId == null || organizationId <= 0) return "";
        return organizationQueryService.handle(new GetOrganizationByIdQuery(organizationId))
                .map(Organization::getLegalName)
                .orElse("");
    }
}