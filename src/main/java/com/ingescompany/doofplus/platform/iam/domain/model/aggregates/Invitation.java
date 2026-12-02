package com.ingescompany.doofplus.platform.iam.domain.model.aggregates;

import com.ingescompany.doofplus.platform.iam.domain.model.commands.SendInvitationCommand;
import com.ingescompany.doofplus.platform.iam.domain.model.valueobjects.InvitationStatus;
import com.ingescompany.doofplus.platform.iam.domain.model.valueobjects.Roles;
import com.ingescompany.doofplus.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import lombok.Getter;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Set;

/**
 * Invitation of a new member of an organization (US55, class-01-iam). The account of the member is created when the
 * invitation is accepted.
 */
@Getter
public class Invitation extends AbstractDomainAggregateRoot<Invitation> {

    /**
     * Privilege of a member without special permissions.
     */
    public static final String NO_PRIVILEGE = "none";

    /**
     * Privilege to sign the release of a batch, only for the QA specialist and the quality manager.
     */
    public static final String RELEASE_PRIVILEGE = "qa-release";

    /**
     * Privileges that an administrator can grant with an invitation.
     */
    public static final Set<String> PRIVILEGES = Set.of(NO_PRIVILEGE, RELEASE_PRIVILEGE, "read-only", "no-final-release");

    private Long id;
    private Long organizationId;
    private String facility;
    private Roles role;
    private String fullName;
    private String email;
    private String note;
    private String privilege;
    private InvitationStatus status;
    private LocalDateTime sentAt;

    private Invitation() {
    }

    /**
     * Creates a pending invitation with its data trimmed and the email in lower case.
     *
     * @param command data of the invitation
     * @param role    role already validated
     * @throws IllegalArgumentException when the privilege is unknown, or it is qa-release for a role that does not
     *                                  review quality
     */
    public Invitation(SendInvitationCommand command, Roles role) {
        this.organizationId = command.organizationId();
        this.facility = command.facility().trim();
        this.role = role;
        this.fullName = command.fullName().trim();
        this.email = command.email().trim().toLowerCase();
        this.note = command.note() == null ? "" : command.note().trim();
        this.privilege = privilegeFor(command.privilege(), role);
        this.status = InvitationStatus.PENDING;
        this.sentAt = LocalDateTime.now(ZoneOffset.UTC);
    }

    /**
     * Rebuilds an invitation read from the database.
     *
     * @return the invitation
     */
    public static Invitation reconstitute(Long id, Long organizationId, String facility, Roles role, String fullName,
                                          String email, String note, InvitationStatus status, LocalDateTime sentAt) {
        return reconstitute(id, organizationId, facility, role, fullName, email, note, NO_PRIVILEGE, status, sentAt);
    }

    /**
     * Rebuilds an invitation read from the database, with the privilege it grants.
     *
     * @return the invitation
     */
    public static Invitation reconstitute(Long id, Long organizationId, String facility, Roles role, String fullName,
                                          String email, String note, String privilege, InvitationStatus status,
                                          LocalDateTime sentAt) {
        var invitation = new Invitation();
        invitation.id = id;
        invitation.organizationId = organizationId;
        invitation.facility = facility;
        invitation.role = role;
        invitation.fullName = fullName;
        invitation.email = email;
        invitation.note = note == null ? "" : note;
        invitation.privilege = privilege == null || privilege.isBlank() ? NO_PRIVILEGE : privilege;
        invitation.status = status;
        invitation.sentAt = sentAt;
        return invitation;
    }

    /**
     * Checks the privilege of an invitation: blank means none, and the release of a batch is only for quality.
     *
     * @param privilege privilege requested by the administrator
     * @param role      role of the member
     * @return the privilege in lower case
     */
    private static String privilegeFor(String privilege, Roles role) {
        if (privilege == null || privilege.isBlank()) return NO_PRIVILEGE;
        var value = privilege.trim().toLowerCase();
        if (!PRIVILEGES.contains(value)) {
            throw new IllegalArgumentException("The privilege is not valid.");
        }
        if (RELEASE_PRIVILEGE.equals(value) && role != Roles.ROLE_QA_SPECIALIST && role != Roles.ROLE_QUALITY_MANAGER) {
            throw new IllegalArgumentException("Only a QA specialist or a quality manager can sign the release of a batch.");
        }
        return value;
    }

    /**
     * Accepts a pending invitation.
     *
     * @return true when it was pending
     */
    public boolean accept() {
        if (status != InvitationStatus.PENDING) return false;
        status = InvitationStatus.ACCEPTED;
        return true;
    }

    /**
     * Expires a pending invitation.
     *
     * @return true when it was pending
     */
    public boolean expire() {
        if (status != InvitationStatus.PENDING) return false;
        status = InvitationStatus.EXPIRED;
        return true;
    }
}
