package com.ingescompany.doofplus.platform.organizations;

import com.ingescompany.doofplus.platform.organizations.application.commandservices.ContactInquiryCommandService;
import com.ingescompany.doofplus.platform.organizations.application.internal.commandservices.ContactInquiryCommandServiceImpl;
import com.ingescompany.doofplus.platform.organizations.application.queryservices.ContactInquiryQueryService;
import com.ingescompany.doofplus.platform.organizations.domain.model.aggregates.ContactInquiry;
import com.ingescompany.doofplus.platform.organizations.domain.model.commands.SendContactInquiryCommand;
import com.ingescompany.doofplus.platform.organizations.domain.model.queries.GetAllContactInquiriesQuery;
import com.ingescompany.doofplus.platform.organizations.domain.model.queries.GetContactInquiryByIdQuery;
import com.ingescompany.doofplus.platform.organizations.domain.repositories.ContactInquiryRepository;
import com.ingescompany.doofplus.platform.organizations.interfaces.rest.ContactInquiriesController;
import com.ingescompany.doofplus.platform.shared.application.outboundservices.email.EmailService;
import com.ingescompany.doofplus.platform.shared.application.result.Result;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ContactInquiryEmailAndBackofficeKeyTest {

    @Test
    void newContactInquiryEmailsTheDoofPlusTeam() {
        var repository = mock(ContactInquiryRepository.class);
        var emailService = mock(EmailService.class);
        when(repository.save(any())).thenAnswer(call -> call.getArgument(0));
        var service = new ContactInquiryCommandServiceImpl(repository, emailService, "doofplus.inges@gmail.com");

        var result = service.handle(new SendContactInquiryCommand(
                "Laura Gómez", "laura@farma.pe", "Queremos información del plan Enterprise."));

        assertThat(result).isInstanceOf(Result.Success.class);
        var bodyCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailService).send(
                eq("doofplus.inges@gmail.com"),
                eq("Nueva consulta de Laura Gómez"),
                bodyCaptor.capture());
        assertThat(bodyCaptor.getValue())
                .contains("Laura Gómez")
                .contains("laura@farma.pe")
                .contains("Queremos información del plan Enterprise.");
    }

    @Test
    void newContactInquirySkipsEmailWhenTeamEmailIsBlank() {
        var repository = mock(ContactInquiryRepository.class);
        var emailService = mock(EmailService.class);
        when(repository.save(any())).thenAnswer(call -> call.getArgument(0));
        var service = new ContactInquiryCommandServiceImpl(repository, emailService, "");

        var result = service.handle(new SendContactInquiryCommand("Laura Gómez", "laura@farma.pe", "Hola"));

        assertThat(result).isInstanceOf(Result.Success.class);
        verify(emailService, never()).send(anyString(), anyString(), anyString());
    }

    @Test
    void getContactInquiriesRequiresValidBackofficeApiKey() {
        var commandService = mock(ContactInquiryCommandService.class);
        var queryService = mock(ContactInquiryQueryService.class);
        var inquiry = new ContactInquiry(new SendContactInquiryCommand("Laura Gómez", "laura@farma.pe", "Consulta"));
        when(queryService.handle(any(GetAllContactInquiriesQuery.class))).thenReturn(List.of(inquiry));
        when(queryService.handle(any(GetContactInquiryByIdQuery.class))).thenReturn(Optional.of(inquiry));
        var controller = new ContactInquiriesController(commandService, queryService, "secret-backoffice-key");

        assertThat(controller.getAllContactInquiries(null).getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(controller.getAllContactInquiries("wrong-key").getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(controller.getContactInquiryById(null, 1L).getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);

        assertThat(controller.getAllContactInquiries("secret-backoffice-key").getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(controller.getContactInquiryById("secret-backoffice-key", 1L).getStatusCode()).isEqualTo(HttpStatus.OK);
    }
}