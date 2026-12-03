package com.ingescompany.doofplus.platform.organizations.application.internal.commandservices;

import com.ingescompany.doofplus.platform.organizations.application.commandservices.ContactInquiryCommandService;
import com.ingescompany.doofplus.platform.organizations.domain.model.aggregates.ContactInquiry;
import com.ingescompany.doofplus.platform.organizations.domain.model.commands.SendContactInquiryCommand;
import com.ingescompany.doofplus.platform.organizations.domain.repositories.ContactInquiryRepository;
import com.ingescompany.doofplus.platform.shared.application.outboundservices.email.EmailService;
import com.ingescompany.doofplus.platform.shared.application.result.ApplicationError;
import com.ingescompany.doofplus.platform.shared.application.result.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ContactInquiryCommandServiceImpl implements ContactInquiryCommandService {
    private static final Logger LOGGER = LoggerFactory.getLogger(ContactInquiryCommandServiceImpl.class);

    private final ContactInquiryRepository contactInquiryRepository;
    private final EmailService emailService;
    private final String teamEmail;

    public ContactInquiryCommandServiceImpl(
            ContactInquiryRepository contactInquiryRepository,
            EmailService emailService,
            @Value("${doofplus.team-email:}") String teamEmail) {
        this.contactInquiryRepository = contactInquiryRepository;
        this.emailService = emailService;
        this.teamEmail = teamEmail;
    }

    @Override
    public Result<ContactInquiry, ApplicationError> handle(SendContactInquiryCommand command) {
        try {
            var contactInquiry = new ContactInquiry(command);
            var saved = contactInquiryRepository.save(contactInquiry);
            notifyTeam(saved);
            return Result.success(saved);
        } catch (IllegalArgumentException e) {
            return Result.failure(ApplicationError.validationError("contact-inquiry", e.getMessage()));
        } catch (Exception e) {
            return Result.failure(ApplicationError.unexpected("send-contact-inquiry", e.getMessage()));
        }
    }

    private void notifyTeam(ContactInquiry inquiry) {
        if (teamEmail == null || teamEmail.isBlank()) return;
        try {
            var subject = "Nueva consulta de %s".formatted(inquiry.getFullName());
            var body = """
                    Nombre: %s
                    Correo: %s

                    Mensaje:
                    %s
                    """.formatted(inquiry.getFullName(), inquiry.getEmail(), inquiry.getMessage());
            emailService.send(teamEmail, subject, body);
        } catch (Exception e) {
            LOGGER.error("Failed to notify team about contact inquiry {}", inquiry.getId(), e);
        }
    }
}