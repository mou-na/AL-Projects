package com.shopsmart.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.shopsmart.dto.ClientRequestDTO;
import com.shopsmart.dto.ClientResponseDTO;
import com.shopsmart.service.ClientService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

	private final ClientService clientService;

	public ClientController(ClientService clientService) {
		this.clientService = clientService;
	}

	@GetMapping
	public List<ClientResponseDTO> findAll() {
		return clientService.findAll();
	}

	@GetMapping("/{id}")
	public ClientResponseDTO findById(@PathVariable Long id) {
		return clientService.findById(id);
	}

	@PostMapping
	public ResponseEntity<ClientResponseDTO> create(@Valid @RequestBody ClientRequestDTO dto) {

		ClientResponseDTO createdClient = clientService.create(dto);

		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(createdClient.id())
				.toUri();

		return ResponseEntity.created(location).body(createdClient);
	}

	@PutMapping("/{id}")
	public ClientResponseDTO update(@PathVariable Long id, @Valid @RequestBody ClientRequestDTO dto) {

		return clientService.update(id, dto);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {

		clientService.delete(id);

		return ResponseEntity.noContent().build();
	}
}
