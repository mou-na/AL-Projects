package com.shopsmart.product_service.dto;

import java.math.BigDecimal;

public record ReservationResponse(Long produitId, int quantite, BigDecimal prixUnitaire, int stockRestant) {
}
