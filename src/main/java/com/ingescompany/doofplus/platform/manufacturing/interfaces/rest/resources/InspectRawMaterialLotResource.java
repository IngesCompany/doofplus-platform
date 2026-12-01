package com.ingescompany.doofplus.platform.manufacturing.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Request resource to record the inspection of a raw material lot.
 */
public record InspectRawMaterialLotResource(
        @Schema(example = "true") Boolean packagingVerified,
        @Schema(example = "true") Boolean identityVerified,
        @Schema(example = "done") String samplingStatus,
        @Schema(example = "W-B04 · Released stock") String storageLocation
) {
}
