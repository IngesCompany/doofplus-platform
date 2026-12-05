package com.ingescompany.doofplus.platform.iam;

import com.ingescompany.doofplus.platform.iam.application.internal.commandservices.InvitationCommandServiceImpl;
import com.ingescompany.doofplus.platform.iam.application.internal.outboundservices.acl.ExternalOrganizationService;
import com.ingescompany.doofplus.platform.iam.application.internal.outboundservices.acl.ExternalSubscriptionService;
import com.ingescompany.doofplus.platform.subscriptions.interfaces.acl.SubscriptionsContextFacade;
import com.ingescompany.doofplus.platform.iam.domain.model.aggregates.Invitation;
import com.ingescompany.doofplus.platform.iam.domain.model.aggregates.User;
import com.ingescompany.doofplus.platform.iam.domain.model.commands.SendInvitationCommand;
import com.ingescompany.doofplus.platform.iam.domain.model.valueobjects.InvitationStatus;
import com.ingescompany.doofplus.platform.iam.domain.model.valueobjects.Roles;
import com.ingescompany.doofplus.platform.iam.domain.repositories.InvitationRepository;
import com.ingescompany.doofplus.platform.iam.domain.repositories.UserRepository;
import com.ingescompany.doofplus.platform.shared.application.outboundservices.email.EmailService;
import com.ingescompany.doofplus.platform.shared.application.result.ApplicationError;
import com.ingescompany.doofplus.platform.shared.application.result.Result;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Rules of the invitations of US55 (as InvitationTests of AW).
 */
class InvitationTest {

    private static final String WEB_APP_URL = "https://doofplus-webapp-open.web.app";

    private static SendInvitationCommand command(String email, String role) {
        return new SendInvitationCommand(1L, " Ate manufacturing ", role, " Óscar Ramos ", email, null);
    }

    private static InvitationCommandServiceImpl newService(
            InvitationRepository invitations,
            UserRepository users,
            EmailService emailService,
            ExternalOrganizationService externalOrganizationService,
            ExternalSubscriptionService externalSubscriptionService) {
        return new InvitationCommandServiceImpl(
                invitations, users, emailService, externalOrganizationService, externalSubscriptionService, WEB_APP_URL);
    }

    @Test
    void aNewInvitationIsPendingWithItsDataTrimmed() {
        var invitation = new Invitation(command(" Oscar.Ramos@Andinos.com.pe ", "internal-auditor"), Roles.ROLE_INTERNAL_AUDITOR);
        assertThat(invitation.getStatus()).isEqualTo(InvitationStatus.PENDING);
        assertThat(invitation.getEmail()).isEqualTo("oscar.ramos@andinos.com.pe");
        assertThat(invitation.getFullName()).isEqualTo("Óscar Ramos");
        assertThat(invitation.getFacility()).isEqualTo("Ate manufacturing");
        assertThat(invitation.getNote()).isEmpty();
        assertThat(invitation.getSentAt()).isNotNull();
    }

    @Test
    void anInvitationGrantsNoPrivilegeUnlessTheAdministratorChoosesOne() {
        assertThat(new Invitation(command("a@b.pe", "qa-specialist"), Roles.ROLE_QA_SPECIALIST).getPrivilege()).isEqualTo("none");
        var release = new SendInvitationCommand(1L, "Ate", "qa-specialist", "María México", "maria@b.pe", null, " QA-Release ");
        assertThat(new Invitation(release, Roles.ROLE_QA_SPECIALIST).getPrivilege()).isEqualTo("qa-release");
    }

    @Test
    void theServiceRejectsAnUnknownPrivilegeAndTheReleaseOutsideQuality() {
        var invitations = mock(InvitationRepository.class);
        var users = mock(UserRepository.class);
        when(users.findByEmail(any())).thenReturn(Optional.empty());
        var service = newService(invitations, users, mock(EmailService.class),
                mock(ExternalOrganizationService.class), mock(ExternalSubscriptionService.class));

        assertThat(code(service.handle(new SendInvitationCommand(1L, "Ate", "qa-specialist", "Elena Paz",
                "elena@b.pe", null, "superuser")))).isEqualTo("VALIDATION_ERROR");
        assertThat(code(service.handle(new SendInvitationCommand(1L, "Ate", "production-supervisor", "Alberto Valle",
                "alberto@b.pe", null, "qa-release")))).isEqualTo("VALIDATION_ERROR");
        verify(invitations, never()).save(any());
    }

    @Test
    void onlyAPendingInvitationIsAcceptedOrExpired() {
        var invitation = new Invitation(command("a@b.pe", "qa-specialist"), Roles.ROLE_QA_SPECIALIST);
        assertThat(invitation.accept()).isTrue();
        assertThat(invitation.expire()).isFalse();
        assertThat(invitation.getStatus()).isEqualTo(InvitationStatus.ACCEPTED);
    }

    @Test
    void theServiceAnswers400And409() {
        var invitations = mock(InvitationRepository.class);
        var users = mock(UserRepository.class);
        var emailService = mock(EmailService.class);
        var organizations = mock(ExternalOrganizationService.class);
        var subscriptions = mock(ExternalSubscriptionService.class);
        var active = mock(User.class);
        when(active.getStatus()).thenReturn("active");
        when(users.findByEmail("maria.mexico@andinos.com.pe")).thenReturn(Optional.of(active));
        when(users.findByEmail("new@andinos.com.pe")).thenReturn(Optional.empty());
        when(users.findByEmail("pending@andinos.com.pe")).thenReturn(Optional.empty());
        when(invitations.existsPendingByEmail("pending@andinos.com.pe")).thenReturn(true);
        when(invitations.save(any())).thenAnswer(call -> call.getArgument(0));
        when(organizations.fetchOrganizationNameById(1L)).thenReturn("Laboratorios Andinos S.A.C.");
        when(subscriptions.fetchUserLimitByOrganizationId(1L)).thenReturn(0);
        var service = newService(invitations, users, emailService, organizations, subscriptions);

        assertThat(code(service.handle(command("not-an-email", "qa-specialist")))).isEqualTo("VALIDATION_ERROR");
        assertThat(code(service.handle(command("new@andinos.com.pe", "chef")))).isEqualTo("VALIDATION_ERROR");
        assertThat(code(service.handle(command("Maria.Mexico@andinos.com.pe", "qa-specialist")))).isEqualTo("INVITATION_CONFLICT");
        assertThat(code(service.handle(command("pending@andinos.com.pe", "qa-specialist")))).isEqualTo("INVITATION_CONFLICT");
        verify(invitations, never()).save(any());

        var sent = service.handle(command("new@andinos.com.pe", "internal-auditor"));
        assertThat(sent).isInstanceOf(Result.Success.class);
        assertThat(((Result.Success<Invitation, ApplicationError>) sent).value().getRole()).isEqualTo(Roles.ROLE_INTERNAL_AUDITOR);
    }

    @Test
    void sendingAnInvitationEmailsTheAcceptInvitationLink() {
        var invitations = mock(InvitationRepository.class);
        var users = mock(UserRepository.class);
        var emailService = mock(EmailService.class);
        var organizations = mock(ExternalOrganizationService.class);
        var subscriptions = mock(ExternalSubscriptionService.class);
        when(users.findByEmail("new@andinos.com.pe")).thenReturn(Optional.empty());
        when(invitations.save(any())).thenAnswer(call -> call.getArgument(0));
        when(organizations.fetchOrganizationNameById(1L)).thenReturn("Laboratorios Andinos S.A.C.");
        when(subscriptions.fetchUserLimitByOrganizationId(1L)).thenReturn(0);
        var service = newService(invitations, users, emailService, organizations, subscriptions);

        var result = service.handle(command("new@andinos.com.pe", "qa-specialist"));

        assertThat(result).isInstanceOf(Result.Success.class);
        var bodyCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailService).send(
                eq("new@andinos.com.pe"),
                eq("Te invitaron a DoofPlus como qa-specialist"),
                bodyCaptor.capture());
        assertThat(bodyCaptor.getValue())
                .contains("Laboratorios Andinos S.A.C.")
                .contains("/sign-in/accept-invitation?")
                .contains("email=new%40andinos.com.pe")
                .contains("organizationId=1")
                .contains("role=qa-specialist");
    }

    @Test
    void invitationRemainsSavedWhenEmailSendingFails() {
        var invitations = mock(InvitationRepository.class);
        var users = mock(UserRepository.class);
        var emailService = mock(EmailService.class);
        var organizations = mock(ExternalOrganizationService.class);
        var subscriptions = mock(ExternalSubscriptionService.class);
        when(users.findByEmail("new@andinos.com.pe")).thenReturn(Optional.empty());
        when(invitations.save(any())).thenAnswer(call -> call.getArgument(0));
        when(organizations.fetchOrganizationNameById(1L)).thenReturn("Laboratorios Andinos S.A.C.");
        doThrow(new RuntimeException("SMTP down")).when(emailService).send(anyString(), anyString(), anyString());
        var service = newService(invitations, users, emailService, organizations, subscriptions);

        var result = service.handle(command("new@andinos.com.pe", "qa-specialist"));

        assertThat(result).isInstanceOf(Result.Success.class);
        verify(invitations).save(any());
    }

    @Test
    void rejectsInvitationWhenPlanUserLimitIsReachedAndAllowsUnlimitedPlan() {
        var invitations = mock(InvitationRepository.class);
        var users = mock(UserRepository.class);
        var emailService = mock(EmailService.class);
        var organizations = mock(ExternalOrganizationService.class);
        var subscriptions = mock(ExternalSubscriptionService.class);
        when(users.findByEmail(any())).thenReturn(Optional.empty());
        when(invitations.save(any())).thenAnswer(call -> call.getArgument(0));
        when(subscriptions.fetchUserLimitByOrganizationId(1L)).thenReturn(10);
        when(users.countByOrganizationId(1L)).thenReturn(8L);
        var pending1 = new Invitation(command("p1@andinos.com.pe", "qa-specialist"), Roles.ROLE_QA_SPECIALIST);
        var pending2 = new Invitation(command("p2@andinos.com.pe", "qa-specialist"), Roles.ROLE_QA_SPECIALIST);
        when(invitations.findAllByOrganizationId(1L)).thenReturn(List.of(pending1, pending2));
        var service = newService(invitations, users, emailService, organizations, subscriptions);

        var blocked = service.handle(command("extra@andinos.com.pe", "qa-specialist"));
        assertThat(code(blocked)).isEqualTo("BUSINESS_RULE_VIOLATION");
        assertThat(((Result.Failure<Invitation, ApplicationError>) blocked).error().details())
                .isEqualTo("iam.invitation.error.userLimitReached");
        verify(invitations, never()).save(any());

        when(subscriptions.fetchUserLimitByOrganizationId(1L)).thenReturn(0);
        var unlimited = service.handle(command("extra@andinos.com.pe", "qa-specialist"));
        assertThat(unlimited).isInstanceOf(Result.Success.class);
        verify(invitations).save(any());
    }

    @Test
    void rejectsInvitationWhenTheLaboratoryHasNoSubscriptionInForce() {
        var invitations = mock(InvitationRepository.class);
        var users = mock(UserRepository.class);
        var subscriptions = mock(ExternalSubscriptionService.class);
        when(users.findByEmail(any())).thenReturn(Optional.empty());
        when(subscriptions.fetchUserLimitByOrganizationId(1L)).thenReturn(SubscriptionsContextFacade.NO_SUBSCRIPTION_IN_FORCE);
        var service = newService(invitations, users, mock(EmailService.class), mock(ExternalOrganizationService.class), subscriptions);

        var blocked = service.handle(command("new@andinos.com.pe", "qa-specialist"));

        assertThat(code(blocked)).isEqualTo("BUSINESS_RULE_VIOLATION");
        assertThat(((Result.Failure<Invitation, ApplicationError>) blocked).error().details())
                .isEqualTo("iam.invitation.error.noSubscriptionInForce");
        verify(invitations, never()).save(any());
    }

    private static String code(Result<Invitation, ApplicationError> result) {
        assertThat(result).isInstanceOf(Result.Failure.class);
        return ((Result.Failure<Invitation, ApplicationError>) result).error().code();
    }
}