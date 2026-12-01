package com.ingescompany.doofplus.platform.manufacturing.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Request resource to allocate a raw material lot to a batch.
 */
public record AllocateRawMaterialLotResource(
        @Schema(example = "B-26041") String batchCode
) {
}
