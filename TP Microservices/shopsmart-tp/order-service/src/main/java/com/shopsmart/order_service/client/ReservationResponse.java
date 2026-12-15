package com.shopsmart.order_service.client;

import java.math.BigDecimal;

public record ReservationResponse(Long produitId, int quantite, BigDecimal prixUnitaire, int stockRestant) {
}