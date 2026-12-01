package com.ingescompany.doofplus.platform.subscriptions.interfaces.rest;

import com.ingescompany.doofplus.platform.subscriptions.application.queryservices.PlanQueryService;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.queries.GetAllPlansQuery;
import com.ingescompany.doofplus.platform.subscriptions.domain.model.queries.GetPlanByIdQuery;
import com.ingescompany.doofplus.platform.subscriptions.interfaces.rest.resources.PlanResource;
import com.ingescompany.doofplus.platform.subscriptions.interfaces.rest.transform.PlanResourceFromEntityAssembler;
import com.ingescompany.doofplus.platform.shared.application.result.ApplicationError;
import com.ingescompany.doofplus.platform.shared.interfaces.rest.transform.ProblemDetailFromApplicationErrorAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

/**
 * Inbound service in the interface layer for subscription plans.
 * The plans are the fixed catalog of DoofPlus (Standard Lab and Enterprise): they are loaded when the platform starts
 * and are only read through the API. GET operations delegate to {@link PlanQueryService}.
 *
 * @since 1.0
 */
@Slf4j
@RestController
@RequestMapping(value = "/api/v1/plans", produces = APPLICATION_JSON_VALUE)
@Tag(name = "Plans", description = "Endpoints for subscription plans")
public class PlansController {
    private final PlanQueryService planQueryService;

    public PlansController(PlanQueryService planQueryService) {
        this.planQueryService = planQueryService;
    }


    /**
     * Gets all plans.
     *
     * @return list of plan resources
     */
    @Operation(summary = "Get all plans", description = "Gets the plans and prices shown to the laboratory administrator")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plans found",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = PlanResource.class))))
    })
    @GetMapping
    public ResponseEntity<?> getAllPlans() {
        log.debug("GET /api/v1/plans");
        var plans = planQueryService.handle(new GetAllPlansQuery());
        return ResponseEntity.ok(plans.stream().map(PlanResourceFromEntityAssembler::toResourceFromEntity).toList());
    }

    /**
     * Gets a plan by ID.
     *
     * @param id Plan ID
     * @return the plan resource if found or not found otherwise
     */
    @Operation(summary = "Get a plan by ID", description = "Gets a plan by the provided ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plan found",
                    content = @Content(schema = @Schema(implementation = PlanResource.class))),
            @ApiResponse(responseCode = "404", description = "Plan not found",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("{id}")
    public ResponseEntity<?> getPlanById(@PathVariable Long id) {
        log.debug("GET /api/v1/plans/{}", id);
        var plan = planQueryService.handle(new GetPlanByIdQuery(id));
        if (plan.isEmpty()) {
            return ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(
                    ApplicationError.notFound("Plan", id.toString()));
        }
        return ResponseEntity.ok(PlanResourceFromEntityAssembler.toResourceFromEntity(plan.get()));
    }
}
