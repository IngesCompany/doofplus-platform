package com.ingescompany.doofplus.platform.organizations.interfaces.rest;

import com.ingescompany.doofplus.platform.organizations.application.commandservices.ContactInquiryCommandService;
import com.ingescompany.doofplus.platform.organizations.application.queryservices.ContactInquiryQueryService;
import com.ingescompany.doofplus.platform.organizations.domain.model.queries.GetAllContactInquiriesQuery;
import com.ingescompany.doofplus.platform.organizations.domain.model.queries.GetContactInquiryByIdQuery;
import com.ingescompany.doofplus.platform.organizations.interfaces.rest.resources.SendContactInquiryResource;
import com.ingescompany.doofplus.platform.organizations.interfaces.rest.transform.ContactInquiryResourceFromEntityAssembler;
import com.ingescompany.doofplus.platform.organizations.interfaces.rest.transform.SendContactInquiryCommandFromResourceAssembler;
import com.ingescompany.doofplus.platform.shared.application.result.ApplicationError;
import com.ingescompany.doofplus.platform.shared.interfaces.rest.transform.ProblemDetailFromApplicationErrorAssembler;
import com.ingescompany.doofplus.platform.shared.interfaces.rest.transform.ResponseEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

/**
 * REST controller that exposes the contact inquiries sent from the public contact us page.
 */
@RestController
@RequestMapping(value = "/api/v1/contact-inquiries", produces = APPLICATION_JSON_VALUE)
@Tag(name = "Contact Inquiries", description = "Contact us form endpoints")
public class ContactInquiriesController {
    public static final String API_KEY_HEADER = "X-Api-Key";

    private final ContactInquiryCommandService commandService;
    private final ContactInquiryQueryService queryService;
    private final String backofficeKey;

    public ContactInquiriesController(
            ContactInquiryCommandService commandService,
            ContactInquiryQueryService queryService,
            @Value("${doofplus.backoffice-key:}") String backofficeKey) {
        this.commandService = commandService;
        this.queryService = queryService;
        this.backofficeKey = backofficeKey;
    }

    @PostMapping
    @Operation(summary = "Send a contact inquiry")
    public ResponseEntity<?> sendContactInquiry(@RequestBody SendContactInquiryResource resource) {
        var command = SendContactInquiryCommandFromResourceAssembler.toCommandFromResource(resource);
        var result = commandService.handle(command);
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                ContactInquiryResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Get every contact inquiry, the most recent first")
    public ResponseEntity<?> getAllContactInquiries(
            @Parameter(in = ParameterIn.HEADER, name = API_KEY_HEADER, required = true)
            @RequestHeader(value = API_KEY_HEADER, required = false) String key) {
        if (!isValidApiKey(key)) {
            return ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(
                    ApplicationError.unauthorized("contact-inquiries", "organizations.contactInquiry.error.apiKey.invalid"));
        }
        var resources = queryService.handle(new GetAllContactInquiriesQuery()).stream()
                .map(ContactInquiryResourceFromEntityAssembler::toResourceFromEntity)
                .toList();
        return ResponseEntity.ok(resources);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a contact inquiry by its identifier")
    public ResponseEntity<?> getContactInquiryById(
            @Parameter(in = ParameterIn.HEADER, name = API_KEY_HEADER, required = true)
            @RequestHeader(value = API_KEY_HEADER, required = false) String key,
            @PathVariable Long id) {
        if (!isValidApiKey(key)) {
            return ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(
                    ApplicationError.unauthorized("contact-inquiries", "organizations.contactInquiry.error.apiKey.invalid"));
        }
        return queryService.handle(new GetContactInquiryByIdQuery(id))
                .<ResponseEntity<?>>map(found -> ResponseEntity.ok(ContactInquiryResourceFromEntityAssembler.toResourceFromEntity(found)))
                .orElseGet(() -> ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(
                        ApplicationError.notFound("ContactInquiry", id.toString())));
    }

    private boolean isValidApiKey(String key) {
        if (backofficeKey == null || backofficeKey.isBlank() || key == null || key.isBlank()) return false;
        return MessageDigest.isEqual(key.getBytes(StandardCharsets.UTF_8), backofficeKey.getBytes(StandardCharsets.UTF_8));
    }
}