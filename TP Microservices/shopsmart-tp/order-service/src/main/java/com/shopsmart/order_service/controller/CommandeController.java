package com.shopsmart.order_service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.shopsmart.order_service.domain.Commande;
import com.shopsmart.order_service.dto.CommandeRequest;
import com.shopsmart.order_service.dto.CommandeResponse;
import com.shopsmart.order_service.service.CommandeService;

@RestController
@RequestMapping("/api/commandes")
public class CommandeController {

	private final CommandeService service;

	public CommandeController(CommandeService service) {
		this.service = service;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public CommandeResponse creer(@RequestBody CommandeRequest request) {
		Commande commande = service.creer(request.produitId(), request.quantite());

		return CommandeResponse.from(commande);
	}

	@GetMapping
	public List<CommandeResponse> lister() {
		return service.lister().stream().map(CommandeResponse::from).toList();
	}
}