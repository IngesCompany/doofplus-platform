package com.ingescompany.doofplus.platform.organizations.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Register organization request resource.
 */
public record RegisterOrganizationResource(@Schema(example = "Laboratorios Andinos S.A.C.") String legalName, @Schema(example = "20512345678") String ruc, @Schema(example = "Peru") String region, @Schema(example = "Carlos Medina") String ownerName) {
}
