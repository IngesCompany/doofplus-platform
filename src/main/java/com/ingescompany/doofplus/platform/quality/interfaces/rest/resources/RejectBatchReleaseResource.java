package com.ingescompany.doofplus.platform.quality.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

public record RejectBatchReleaseResource(
        @Schema(example = "1") Long signedBy,
        @Schema(example = "rejected") String decision
) {
}