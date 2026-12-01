package com.ingescompany.doofplus.platform.organizations.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Create user profile request resource.
 */
public record CreateUserProfileResource(@Schema(example = "1") Long userId, @Schema(example = "1") Long organizationId, @Schema(example = "María") String firstName, @Schema(example = "México") String lastName,
                                        @Schema(example = "maria.mexico@andinos.com.pe") String email, @Schema(example = "Quality") String area, @Schema(example = "Lima QC lab") String site, @Schema(example = "en") String language) {
}
