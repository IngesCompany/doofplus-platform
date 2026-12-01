package com.ingescompany.doofplus.platform.manufacturing.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Request resource to release a production batch.
 *
 * @param releasedBy name of the person who releases the batch
 */
public record ReleaseProductionBatchResource(@Schema(example = "Lucía Paredes") String releasedBy) {
}
