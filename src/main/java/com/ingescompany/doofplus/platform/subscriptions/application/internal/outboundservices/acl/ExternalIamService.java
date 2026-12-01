package com.ingescompany.doofplus.platform.subscriptions.application.internal.outboundservices.acl;

import com.ingescompany.doofplus.platform.iam.interfaces.acl.IamContextFacade;
import org.springframework.stereotype.Service;

/**
 * Outbound service of Subscriptions to the IAM bounded context.
 * It reads the organization of the signed-in user through {@link IamContextFacade}, without using the IAM model.
 */
@Service
public class ExternalIamService {
    private final IamContextFacade iamContextFacade;

    public ExternalIamService(IamContextFacade iamContextFacade) {
        this.iamContextFacade = iamContextFacade;
    }

    /**
     * Returns the organization of a user.
     *
     * @param email the email of the user
     * @return the organization id, or 0 when the user does not exist
     */
    public Long fetchOrganizationIdByEmail(String email) {
        if (email == null || email.isBlank()) return 0L;
        var userId = iamContextFacade.fetchUserIdByEmail(email.trim().toLowerCase());
        if (userId == null || userId <= 0) return 0L;
        var organizationId = iamContextFacade.fetchOrganizationIdByUserId(userId);
        return organizationId == null ? 0L : organizationId;
    }
}
