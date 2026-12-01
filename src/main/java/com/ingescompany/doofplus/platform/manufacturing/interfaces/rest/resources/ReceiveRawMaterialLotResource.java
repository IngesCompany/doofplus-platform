package com.ingescompany.doofplus.platform.manufacturing.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Request resource to receive a raw material lot. The expiry date uses yyyy-MM-dd.
 */
public record ReceiveRawMaterialLotResource(
        @Schema(example = "RM-26098") String code,
        @Schema(example = "RCV-26098") String receiptCode,
        @Schema(example = "Paracetamol (API)") String material,
        @Schema(example = "api") String category,
        @Schema(example = "Meridian Ingredients") String supplier,
        @Schema(example = "MI-AC-0911") String supplierLot,
        @Schema(example = "500 kg · 20 sealed drums") String quantity,
        @Schema(example = "2028-08-31") String expiryDate,
        @Schema(example = "W-B04 · Released stock") String storageLocation,
        @Schema(example = "CoA_MI-AC-0911.pdf") String certificate
) {
}
