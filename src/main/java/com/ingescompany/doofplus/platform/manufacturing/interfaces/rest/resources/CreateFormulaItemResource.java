package com.ingescompany.doofplus.platform.manufacturing.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Request resource of a line of a master formula.
 */
public record CreateFormulaItemResource(
        @Schema(example = "component") String kind,
        @Schema(example = "Paracetamol (API)") String name,
        @Schema(example = "Active ingredient") String role,
        @Schema(example = "60.0 kg") String target,
        @Schema(example = "± 0.5 %") String tolerance,
        @Schema(example = "Meridian Ingredients · RM-26098") String control
) {
}
