package com.ingescompany.doofplus.platform.manufacturing.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Request resource to update the progress of a production batch.
 *
 * @param progress progress from 0 to 100
 */
public record UpdateBatchProgressResource(@Schema(example = "65") Integer progress) {
}
