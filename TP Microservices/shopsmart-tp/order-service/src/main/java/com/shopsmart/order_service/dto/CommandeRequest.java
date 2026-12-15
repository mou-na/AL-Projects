package com.shopsmart.order_service.dto;

public record CommandeRequest(Long produitId, int quantite) {
}