package com.ingescompany.doofplus.platform.iam.application.internal.commandservices;

import com.ingescompany.doofplus.platform.iam.application.commandservices.InvitationCommandService;
import com.ingescompany.doofplus.platform.iam.application.internal.outboundservices.acl.ExternalOrganizationService;
import com.ingescompany.doofplus.platform.iam.application.internal.outboundservices.acl.ExternalSubscriptionService;
import com.ingescompany.doofplus.platform.iam.domain.model.aggregates.Invitation;
import com.ingescompany.doofplus.platform.iam.domain.model.commands.SendInvitationCommand;
import com.ingescompany.doofplus.platform.iam.domain.model.valueobjects.InvitationStatus;
import com.ingescompany.doofplus.platform.iam.domain.model.valueobjects.Roles;
import com.ingescompany.doofplus.platform.iam.domain.repositories.InvitationRepository;
import com.ingescompany.doofplus.platform.iam.domain.repositories.UserRepository;
import com.ingescompany.doofplus.platform.shared.application.outboundservices.email.EmailService;
import com.ingescompany.doofplus.platform.shared.application.result.ApplicationError;
import com.ingescompany.doofplus.platform.shared.application.result.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

/**
 * Sends the invitations of US55.
 */
@Service
public class InvitationCommandServiceImpl implements InvitationCommandService {

    private static final Logger LOGGER = LoggerFactory.getLogger(InvitationCommandServiceImpl.class);
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final InvitationRepository invitationRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final ExternalOrganizationService externalOrganizationService;
    private final ExternalSubscriptionService externalSubscriptionService;
    private final String webApplicationUrl;

    public InvitationCommandServiceImpl(
            InvitationRepository invitationRepository,
            UserRepository userRepository,
            EmailService emailService,
            ExternalOrganizationService externalOrganizationService,
            ExternalSubscriptionService externalSubscriptionService,
            @Value("${doofplus.web-application-url:https://doofplus-webapp-open.web.app}") String webApplicationUrl) {
        this.invitationRepository = invitationRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.externalOrganizationService = externalOrganizationService;
        this.externalSubscriptionService = externalSubscriptionService;
        this.webApplicationUrl = webApplicationUrl;
    }

    @Override
    public Result<Invitation, ApplicationError> handle(SendInvitationCommand command) {
        if (isBlank(command.fullName()) || isBlank(command.facility()) || isBlank(command.email())
                || !EMAIL.matcher(command.email().trim()).matches() || command.organizationId() == null) {
            return Result.failure(ApplicationError.validationError("invitation",
                    "The organization, the full name, a valid email and the facility are required."));
        }
        Roles role;
        try {
            role = Roles.fromKey(command.role());
        } catch (IllegalArgumentException e) {
            return Result.failure(ApplicationError.validationError("role", "The role is not valid."));
        }
        // US55: the account of an invited member exists in the invited status until the invitation is accepted.
        var email = command.email().trim().toLowerCase();
        var user = userRepository.findByEmail(email);
        if ((user.isPresent() && !"invited".equals(user.get().getStatus()))
                || invitationRepository.existsPendingByEmail(email)) {
            return Result.failure(ApplicationError.conflict("Invitation",
                    "A user or a pending invitation already uses the email."));
        }
        Invitation invitation;
        try {
            invitation = new Invitation(command, role);
        } catch (IllegalArgumentException e) {
            return Result.failure(ApplicationError.validationError("privilege", e.getMessage()));
        }

        int userLimit = externalSubscriptionService.fetchUserLimitByOrganizationId(command.organizationId());
        if (userLimit < 0) {
            return Result.failure(ApplicationError.businessRuleViolation(
                    "subscription", "iam.invitation.error.noSubscriptionInForce"));
        }
        if (userLimit > 0) {
            long usersCount = userRepository.countByOrganizationId(command.organizationId());
            long pendingCount = invitationRepository.findAllByOrganizationId(command.organizationId()).stream()
                    .filter(existing -> existing.getStatus() == InvitationStatus.PENDING)
                    .count();
            if (usersCount + pendingCount >= userLimit) {
                return Result.failure(ApplicationError.businessRuleViolation(
                        "user-limit", "iam.invitation.error.userLimitReached"));
            }
        }

        var saved = invitationRepository.save(invitation);
        sendInvitationEmail(saved, toRoleKey(role));
        return Result.success(saved);
    }

    private void sendInvitationEmail(Invitation invitation, String roleKey) {
        try {
            var baseUrl = webApplicationUrl == null ? "" : webApplicationUrl.replaceAll("/+$", "");
            var link = "%s/sign-in/accept-invitation?email=%s&organizationId=%s&role=%s&name=%s".formatted(
                    baseUrl,
                    encode(invitation.getEmail()),
                    encode(String.valueOf(invitation.getOrganizationId())),
                    encode(roleKey),
                    encode(invitation.getFullName()));
            var organizationName = externalOrganizationService.fetchOrganizationNameById(invitation.getOrganizationId());
            var laboratory = isBlank(organizationName) ? "DoofPlus" : organizationName;
            var subject = "Te invitaron a DoofPlus como %s".formatted(roleKey);
            var body = """
                    Hola %s,

                    Te invitaron a unirte a %s en DoofPlus con el rol %s.

                    Acepta tu invitación y crea tu cuenta en el siguiente enlace:
                    %s
                    """.formatted(invitation.getFullName(), laboratory, roleKey, link);
            emailService.send(invitation.getEmail(), subject, body);
        } catch (Exception e) {
            LOGGER.error("Failed to send invitation email to {}", invitation.getEmail(), e);
        }
    }

    private static String toRoleKey(Roles role) {
        return role.name().replaceFirst("^ROLE_", "").toLowerCase().replace('_', '-');
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}