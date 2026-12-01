package com.ingescompany.doofplus.platform.manufacturing.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Request resource to approve a master formula.
 */
public record ApproveMasterFormulaResource(
        @Schema(example = "Lucía Paredes") String approvedBy
) {
}
