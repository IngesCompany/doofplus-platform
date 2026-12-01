package com.ingescompany.doofplus.platform.organizations.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Add facility request resource. The type goes in kebab case (manufacturing or qc-laboratory).
 */
public record AddFacilityResource(@Schema(example = "1") Long organizationId, @Schema(example = "Ate") String name, @Schema(example = "manufacturing") String type, @Schema(example = "America/Lima") String timezone) {
}
