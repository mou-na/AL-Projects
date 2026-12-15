
package com.shopsmart.product_service.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shopsmart.product_service.dto.ProduitResponse;
import com.shopsmart.product_service.dto.ReservationRequest;
import com.shopsmart.product_service.dto.ReservationResponse;
import com.shopsmart.product_service.service.ProduitService;

@RestController
@RequestMapping("/api/produits")
public class ProduitController {

	private final ProduitService service;

	public ProduitController(ProduitService service) {
		this.service = service;
	}

	// GET /api/produits
	@GetMapping
	public List<ProduitResponse> lister() {
		return service.lister().stream().map(ProduitResponse::from).toList();
	}

	// GET /api/produits/{id}
	@GetMapping("/{id}")
	public ProduitResponse trouver(@PathVariable Long id) {
		return ProduitResponse.from(service.trouver(id));
	}

	// POST /api/produits/{id}/reserver
	@PostMapping("/{id}/reserver")
	public ReservationResponse reserver(@PathVariable Long id, @RequestBody ReservationRequest request) {

		return service.reserver(id, request.quantite());
	}
}
