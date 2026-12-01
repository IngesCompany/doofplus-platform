package com.ingescompany.doofplus.platform.organizations.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Send contact inquiry request resource.
 */
public record SendContactInquiryResource(@Schema(example = "Lucía Paredes") String fullName, @Schema(example = "lucia.paredes@labandino.com.pe") String email, @Schema(example = "We have two plants in Lima. Does the Standard Lab plan cover both, or do we need Enterprise?") String message) {
}
