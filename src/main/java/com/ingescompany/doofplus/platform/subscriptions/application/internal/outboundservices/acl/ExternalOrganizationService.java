package com.ingescompany.doofplus.platform.subscriptions.application.internal.outboundservices.acl;

import com.ingescompany.doofplus.platform.organizations.interfaces.acl.OrganizationsContextFacade;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.valueobjects.OrganizationId;
import org.springframework.stereotype.Service;

/**
 * Outbound service of the Subscriptions bounded context that asks the Organizations bounded context,
 * through its context facade, whether an organization exists.
 *
 * @author Nestor Daniel Rojas Ambicho
 */
@Service
public class ExternalOrganizationService {

    private final OrganizationsContextFacade organizationsContextFacade;

    /**
     * Creates the service.
     *
     * @param organizationsContextFacade the context facade of the Organizations bounded context
     */
    public ExternalOrganizationService(OrganizationsContextFacade organizationsContextFacade) {
        this.organizationsContextFacade = organizationsContextFacade;
    }

    /**
     * Tells whether the organization of a subscription exists.
     *
     * @param organizationId the organization id
     * @return true when the organization exists
     */
    public boolean existsOrganization(OrganizationId organizationId) {
        return organizationId != null && organizationsContextFacade.existsOrganizationById(organizationId.value());
    }
}
