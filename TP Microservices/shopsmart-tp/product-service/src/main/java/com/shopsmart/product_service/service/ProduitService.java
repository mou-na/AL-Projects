package com.shopsmart.product_service.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.shopsmart.product_service.domain.Produit;
import com.shopsmart.product_service.dto.ReservationResponse;
import com.shopsmart.product_service.repository.ProduitRepository;

@Service
public class ProduitService {

	private final ProduitRepository repository;

	public ProduitService(ProduitRepository repository) {
		this.repository = repository;
	}

	public List<Produit> lister() {
		return repository.findAll();
	}

	public Produit trouver(Long id) {
		return repository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable"));
	}

	@Transactional
	public ReservationResponse reserver(Long id, int quantite) {

		if (quantite <= 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantité invalide");
		}

		Produit produit = trouver(id);

		if (produit.getStock() < quantite) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock insuffisant");
		}

		produit.setStock(produit.getStock() - quantite);

		return new ReservationResponse(produit.getId(), quantite, produit.getPrix(), produit.getStock());
	}
}