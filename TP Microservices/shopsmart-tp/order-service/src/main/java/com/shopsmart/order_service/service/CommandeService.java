package com.shopsmart.order_service.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import com.shopsmart.order_service.client.ReservationRequest;
import com.shopsmart.order_service.client.ReservationResponse;
import com.shopsmart.order_service.domain.Commande;
import com.shopsmart.order_service.repository.CommandeRepository;

@Service
public class CommandeService {

	private final CommandeRepository repository;
	private final RestClient produitClient;

	public CommandeService(CommandeRepository repository, RestClient produitClient) {
		this.repository = repository;
		this.produitClient = produitClient;
	}

	public Commande creer(Long produitId, int quantite) {

		if (quantite <= 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantité invalide");
		}

		try {
			ReservationResponse reservation = produitClient.post().uri("/api/produits/{id}/reserver", produitId)
					.contentType(MediaType.APPLICATION_JSON).body(new ReservationRequest(quantite)).retrieve()
					.body(ReservationResponse.class);

			return repository.save(new Commande(produitId, quantite, reservation.prixUnitaire()));

		} catch (HttpClientErrorException.Conflict e) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock insuffisant");

		} catch (HttpClientErrorException.NotFound e) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable");

		} catch (ResourceAccessException e) {
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Catalogue indisponible");
		}
	}

	public List<Commande> lister() {
		return repository.findAll();
	}
}