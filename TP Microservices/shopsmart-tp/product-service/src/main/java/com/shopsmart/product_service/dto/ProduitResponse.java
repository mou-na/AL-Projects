package com.shopsmart.product_service.dto;

import java.math.BigDecimal;

import com.shopsmart.product_service.domain.Produit;

public record ProduitResponse(Long id, String reference, String nom, BigDecimal prix, int stock) {
	public static ProduitResponse from(Produit p) {
		return new ProduitResponse(p.getId(), p.getReference(), p.getNom(), p.getPrix(), p.getStock());
	}
}
