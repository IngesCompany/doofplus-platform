package com.ingescompany.doofplus.platform.quality.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

public record RequestBatchReleaseResource(
        @Schema(example = "1") Long batchId,
        @Schema(example = "B-26041") String batchCode,
        @Schema(example = "1") Long requestedBy
) {
}