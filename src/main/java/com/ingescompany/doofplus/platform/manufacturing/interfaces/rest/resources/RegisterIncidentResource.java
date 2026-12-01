package com.ingescompany.doofplus.platform.manufacturing.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Register Incident resource.
 */
public record RegisterIncidentResource(
        @Schema(example = "Granulator stopped by a seal failure") String description,
        @Schema(example = "major") String severity
) {
}
