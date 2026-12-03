package com.ingescompany.doofplus.platform.iam.application.internal.outboundservices.acl;

import com.ingescompany.doofplus.platform.organizations.interfaces.acl.OrganizationsContextFacade;
import org.springframework.stereotype.Service;

/**
 * Outbound ACL service of IAM to read organization details from Organizations.
 */
@Service("iamExternalOrganizationService")
public class ExternalOrganizationService {

    private final OrganizationsContextFacade organizationsContextFacade;

    public ExternalOrganizationService(OrganizationsContextFacade organizationsContextFacade) {
        this.organizationsContextFacade = organizationsContextFacade;
    }

    public String fetchOrganizationNameById(Long organizationId) {
        return organizationsContextFacade.fetchOrganizationNameById(organizationId);
    }
}