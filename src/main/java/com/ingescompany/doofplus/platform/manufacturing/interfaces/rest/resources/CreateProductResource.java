package com.ingescompany.doofplus.platform.manufacturing.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Request resource to register a product.
 */
public record CreateProductResource(
        @Schema(example = "AC500") String code,
        @Schema(example = "Paracetamol 500 mg") String name,
        @Schema(example = "Tablet") String dosageForm
) {
}
