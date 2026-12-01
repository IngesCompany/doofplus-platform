package com.ingescompany.doofplus.platform.manufacturing.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Request resource to update a product.
 */
public record UpdateProductResource(
        @Schema(example = "Paracetamol 500 mg") String name,
        @Schema(example = "Tablet") String dosageForm
) {
}
