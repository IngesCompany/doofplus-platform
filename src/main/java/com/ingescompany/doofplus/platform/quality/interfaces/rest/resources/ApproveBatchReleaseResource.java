package com.ingescompany.doofplus.platform.quality.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

public record ApproveBatchReleaseResource(
        @Schema(example = "1") Long signedBy,
        @Schema(example = "SIG-2026-0042") String signatureReference,
        @Schema(example = "approved") String decision
) {
}