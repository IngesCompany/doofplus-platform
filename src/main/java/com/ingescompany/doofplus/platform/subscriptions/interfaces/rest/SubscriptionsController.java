package com.ingescompany.doofplus.platform.subscriptions.interfaces.rest;

import com.ingescompany.doofplus.platform.subscriptions.application.commandservices.SubscriptionCommandService;
import com.ingescompany.doofplus.platform.subscriptions.application.internal.outboundservices.acl.ExternalIamService;
import com.ingescompany.doofplus.platform.subscriptions.application.queryservices.SubscriptionQueryService;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.commands.CancelSubscriptionCommand;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.commands.ChangeSubscriptionPlanCommand;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.valueobjects.BillingCycle;
import com.ingescompany.doofplus.platform.subscriptions.interfaces.rest.resources.ChangeSubscriptionPlanResource;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.commands.PaySubscriptionCommand;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.queries.GetAllSubscriptionsByOrganizationIdQuery;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.queries.GetSubscriptionByIdQuery;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.valueobjects.OrganizationId;
import com.ingescompany.doofplus.platform.subscriptions.interfaces.rest.resources.CreateSubscriptionResource;
import com.ingescompany.doofplus.platform.subscriptions.interfaces.rest.resources.PaySubscriptionResource;
import com.ingescompany.doofplus.platform.subscriptions.interfaces.rest.resources.SubscriptionResource;
import com.ingescompany.doofplus.platform.subscriptions.interfaces.rest.transform.CreateSubscriptionCommandFromResourceAssembler;
import com.ingescompany.doofplus.platform.subscriptions.interfaces.rest.transform.SubscriptionResourceFromEntityAssembler;
import com.ingescompany.doofplus.platform.shared.application.result.ApplicationError;
import com.ingescompany.doofplus.platform.shared.interfaces.rest.transform.ProblemDetailFromApplicationErrorAssembler;
import com.ingescompany.doofplus.platform.shared.interfaces.rest.transform.ResponseEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

/**
 * Inbound service in the interface layer for subscriptions.
 * POST operations delegate to {@link SubscriptionCommandService}; GET operations delegate to {@link SubscriptionQueryService}.
 * Only the creation is public (registration of a new laboratory): every other operation is for the administrator of the
 * laboratory that owns the subscription (US51 to US53), and answers 403 for any other user.
 * A subscription is activated or renewed only by an approved payment ({@code POST /{id}/payments}).
 *
 * @since 1.0
 */
@Slf4j
@RestController
@RequestMapping(value = "/api/v1/subscriptions", produces = APPLICATION_JSON_VALUE)
@Tag(name = "Subscriptions", description = "Endpoints for subscriptions")
public class SubscriptionsController {
    private static final String ADMINISTRATOR_AUTHORITY = "ROLE_ADMINISTRATOR";
    private static final String NOT_OWN_SUBSCRIPTION = "subscription.error.notOwnOrganization";

    private final SubscriptionCommandService subscriptionCommandService;
    private final SubscriptionQueryService subscriptionQueryService;
    private final ExternalIamService externalIamService;

    public SubscriptionsController(SubscriptionCommandService subscriptionCommandService,
                                   SubscriptionQueryService subscriptionQueryService,
                                   ExternalIamService externalIamService) {
        this.subscriptionCommandService = subscriptionCommandService;
        this.subscriptionQueryService = subscriptionQueryService;
        this.externalIamService = externalIamService;
    }

    /**
     * Selects a plan for an organization (US51). The subscription starts as pending.
     *
     * @param resource the request payload
     * @return the created subscription, not found when the plan does not exist, or conflict when the organization is already subscribed
     */
    @Operation(summary = "Create a subscription", description = "Selects a plan for an organization; the subscription starts as PENDING")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Subscription created",
                    content = @Content(schema = @Schema(implementation = SubscriptionResource.class))),
            @ApiResponse(responseCode = "400", description = "Bad request",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Plan not found",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Conflict - the organization already has a pending or active subscription",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping
    public ResponseEntity<?> createSubscription(@Valid @RequestBody CreateSubscriptionResource resource) {
        log.debug("POST /api/v1/subscriptions - organizationId={}, planId={}", resource.organizationId(), resource.planId());
        var result = subscriptionCommandService.handle(CreateSubscriptionCommandFromResourceAssembler.toCommandFromResource(resource));
        return ResponseEntityAssembler.toResponseEntityFromResult(result, SubscriptionResourceFromEntityAssembler::toResourceFromEntity, HttpStatus.CREATED);
    }

    /**
     * Pays the next billing period with Niubiz (US52). An approved payment activates a pending
     * subscription or renews an active one.
     *
     * @param id       Subscription ID
     * @param resource the card token created by the Niubiz payment form
     * @return the paid subscription, not found, 409 when it cannot be paid, or 422 when the charge is rejected
     */
    @Operation(summary = "Pay a subscription", description = "Charges the plan price with Niubiz; an approved payment activates a PENDING subscription or renews an ACTIVE one")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "403", description = "Forbidden - only the administrator of the laboratory of the subscription",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "200", description = "Payment approved",
                    content = @Content(schema = @Schema(implementation = SubscriptionResource.class))),
            @ApiResponse(responseCode = "400", description = "Bad request",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Subscription or plan not found",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Conflict - the subscription is not pending or active",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "422", description = "Niubiz rejected the charge",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "503", description = "Niubiz is not available; the payment is not recorded",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("{id}/payments")
    public ResponseEntity<?> paySubscription(@PathVariable Long id, @Valid @RequestBody PaySubscriptionResource resource) {
        log.debug("POST /api/v1/subscriptions/{}/payments", id);
        var rejection = rejectUnlessOwnSubscription(id);
        if (rejection.isPresent()) return rejection.get();
        var result = subscriptionCommandService.handle(new PaySubscriptionCommand(id, resource.cardToken()));
        return ResponseEntityAssembler.toResponseEntityFromResult(result, SubscriptionResourceFromEntityAssembler::toResourceFromEntity, HttpStatus.OK);
    }


    /**
     * Changes the plan and the billing cycle of a pending or active subscription (US53).
     *
     * @param id       Subscription ID
     * @param resource the new plan and billing cycle
     * @return the updated subscription, not found, or 409 when it is not pending or active
     */
    @Operation(summary = "Change the plan of a subscription", description = "Changes the plan and the billing cycle of a PENDING or ACTIVE subscription; the new price is charged in the next payment")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "403", description = "Forbidden - only the administrator of the laboratory of the subscription",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "200", description = "Plan changed",
                    content = @Content(schema = @Schema(implementation = SubscriptionResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid plan or billing cycle",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Subscription or plan not found",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Conflict - the subscription is not pending or active",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping("{id}/plan")
    public ResponseEntity<?> changeSubscriptionPlan(@PathVariable Long id, @Valid @RequestBody ChangeSubscriptionPlanResource resource) {
        log.debug("PUT /api/v1/subscriptions/{}/plan", id);
        var rejection = rejectUnlessOwnSubscription(id);
        if (rejection.isPresent()) return rejection.get();
        var command = new ChangeSubscriptionPlanCommand(id, resource.planId(), BillingCycle.valueOf(resource.billingCycle()));
        var result = subscriptionCommandService.handle(command);
        return ResponseEntityAssembler.toResponseEntityFromResult(result, SubscriptionResourceFromEntityAssembler::toResourceFromEntity, HttpStatus.OK);
    }


    /**
     * Cancels an active subscription (US53).
     *
     * @param id Subscription ID
     * @return the cancelled subscription, not found, or 409 when it is not active
     */
    @Operation(summary = "Cancel a subscription", description = "Cancels an ACTIVE subscription; the access stays until the end of the paid period")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "403", description = "Forbidden - only the administrator of the laboratory of the subscription",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "200", description = "Subscription cancelled",
                    content = @Content(schema = @Schema(implementation = SubscriptionResource.class))),
            @ApiResponse(responseCode = "404", description = "Subscription not found",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Conflict - the subscription is not active",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("{id}/cancellations")
    public ResponseEntity<?> cancelSubscription(@PathVariable Long id) {
        log.debug("POST /api/v1/subscriptions/{}/cancellations", id);
        var rejection = rejectUnlessOwnSubscription(id);
        if (rejection.isPresent()) return rejection.get();
        var result = subscriptionCommandService.handle(new CancelSubscriptionCommand(id));
        return ResponseEntityAssembler.toResponseEntityFromResult(result, SubscriptionResourceFromEntityAssembler::toResourceFromEntity, HttpStatus.OK);
    }

    /**
     * Gets a subscription by ID.
     *
     * @param id Subscription ID
     * @return the subscription resource if found or not found otherwise
     */
    @Operation(summary = "Get a subscription by ID", description = "Gets a subscription by the provided ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "403", description = "Forbidden - only the administrator of the laboratory of the subscription",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "200", description = "Subscription found",
                    content = @Content(schema = @Schema(implementation = SubscriptionResource.class))),
            @ApiResponse(responseCode = "404", description = "Subscription not found",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("{id}")
    public ResponseEntity<?> getSubscriptionById(@PathVariable Long id) {
        log.debug("GET /api/v1/subscriptions/{}", id);
        var rejection = rejectUnlessOwnSubscription(id);
        if (rejection.isPresent()) return rejection.get();
        var subscription = subscriptionQueryService.handle(new GetSubscriptionByIdQuery(id));
        return ResponseEntity.ok(SubscriptionResourceFromEntityAssembler.toResourceFromEntity(subscription.get()));
    }

    /**
     * Gets the subscriptions of an organization.
     *
     * @param organizationId Organization ID
     * @return list of subscription resources
     */
    @Operation(summary = "Get subscriptions by organization", description = "Gets the subscriptions of the provided organization")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "403", description = "Forbidden - only the administrator of the laboratory of the subscription",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "200", description = "Subscriptions found",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = SubscriptionResource.class)))),
            @ApiResponse(responseCode = "400", description = "Bad request",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping
    public ResponseEntity<?> getSubscriptionsByOrganizationId(
            @Parameter(name = "organizationId", description = "Organization ID", required = true)
            @RequestParam Long organizationId) {
        log.debug("GET /api/v1/subscriptions?organizationId={}", organizationId);
        if (organizationId <= 0) {
            return ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(
                    ApplicationError.validationError("organizationId", "subscription.error.organizationId.invalid"));
        }
        if (!isAdministratorOf(organizationId)) return forbidden();
        var subscriptions = subscriptionQueryService.handle(
                new GetAllSubscriptionsByOrganizationIdQuery(new OrganizationId(organizationId)));
        return ResponseEntity.ok(subscriptions.stream().map(SubscriptionResourceFromEntityAssembler::toResourceFromEntity).toList());
    }

    /**
     * Checks that the subscription exists and that the signed-in user is the administrator of its laboratory.
     *
     * @param id Subscription ID
     * @return a 404 or 403 response, or empty when the subscription can be used
     */
    private Optional<ResponseEntity<?>> rejectUnlessOwnSubscription(Long id) {
        var subscription = subscriptionQueryService.handle(new GetSubscriptionByIdQuery(id));
        if (subscription.isEmpty()) {
            return Optional.of(ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(
                    ApplicationError.notFound("Subscription", id.toString())));
        }
        if (!isAdministratorOf(subscription.get().getOrganizationId().value())) return Optional.of(forbidden());
        return Optional.empty();
    }

    /**
     * Tells whether the signed-in user is an administrator of the given laboratory.
     *
     * @param organizationId the laboratory
     * @return true when the user has the administrator role and belongs to that laboratory
     */
    private boolean isAdministratorOf(Long organizationId) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || organizationId == null) return false;
        var administrator = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(ADMINISTRATOR_AUTHORITY::equals);
        return administrator && organizationId.equals(externalIamService.fetchOrganizationIdByEmail(authentication.getName()));
    }

    private static ResponseEntity<?> forbidden() {
        return ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(
                ApplicationError.forbidden("subscriptions", NOT_OWN_SUBSCRIPTION));
    }
}
