
package com.shopsmart.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopsmart.dto.CommandeRequestDTO;
import com.shopsmart.dto.CommandeResponseDTO;
import com.shopsmart.dto.LigneCommandeRequestDTO;
import com.shopsmart.entity.Client;
import com.shopsmart.entity.Commande;
import com.shopsmart.entity.LigneCommande;
import com.shopsmart.entity.Produit;
import com.shopsmart.entity.StatutCommande;
import com.shopsmart.exception.BusinessException;
import com.shopsmart.exception.ResourceNotFoundException;
import com.shopsmart.exception.StockInsuffisantException;
import com.shopsmart.mapper.CommandeMapper;
import com.shopsmart.repository.ClientRepository;
import com.shopsmart.repository.CommandeRepository;
import com.shopsmart.repository.ProduitRepository;

@Service
public class CommandeService {

	private final CommandeRepository commandeRepository;
	private final ClientRepository clientRepository;
	private final ProduitRepository produitRepository;
	private final CommandeMapper mapper;

	public CommandeService(CommandeRepository commandeRepository, ClientRepository clientRepository,
			ProduitRepository produitRepository, CommandeMapper mapper) {

		this.commandeRepository = commandeRepository;
		this.clientRepository = clientRepository;
		this.produitRepository = produitRepository;
		this.mapper = mapper;
	}

	@Transactional(readOnly = true)
	public List<CommandeResponseDTO> findAll() {

		return commandeRepository.findAll().stream().map(mapper::toResponse).toList();
	}

	@Transactional(readOnly = true)
	public CommandeResponseDTO findById(Long id) {

		Commande commande = commandeRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Commande introuvable avec l'id " + id));

		return mapper.toResponse(commande);
	}

	@Transactional
	public CommandeResponseDTO create(CommandeRequestDTO dto) {

		Client client = clientRepository.findById(dto.clientId())
				.orElseThrow(() -> new ResourceNotFoundException("Client introuvable avec l'id " + dto.clientId()));

		Commande commande = new Commande();
		commande.setClient(client);
		commande.setDateCommande(LocalDateTime.now());
		commande.setStatut(StatutCommande.EN_ATTENTE);

		for (LigneCommandeRequestDTO ligneDTO : dto.lignes()) {

			Produit produit = produitRepository.findById(ligneDTO.produitId()).orElseThrow(
					() -> new ResourceNotFoundException("Produit introuvable avec l'id " + ligneDTO.produitId()));

			if (produit.getStock() < ligneDTO.quantite()) {
				throw new StockInsuffisantException("Stock insuffisant pour le produit : " + produit.getNom());
			}

			produit.setStock(produit.getStock() - ligneDTO.quantite());

			LigneCommande ligne = new LigneCommande();

			ligne.setProduit(produit);
			ligne.setQuantite(ligneDTO.quantite());

			ligne.setPrixUnitaire(produit.getPrix());

			commande.addLigne(ligne);
		}

		Commande savedCommande = commandeRepository.save(commande);

		return mapper.toResponse(savedCommande);
	}

	@Transactional
	public CommandeResponseDTO changerStatut(Long id, StatutCommande cible) {

		Commande commande = commandeRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Commande introuvable avec l'id " + id));

		StatutCommande statutActuel = commande.getStatut();

		if (!statutActuel.peutPasserA(cible)) {
			throw new BusinessException("Transition interdite : " + statutActuel + " vers " + cible);
		}

		if (cible == StatutCommande.ANNULEE) {

			for (LigneCommande ligne : commande.getLignes()) {

				Produit produit = ligne.getProduit();

				produit.setStock(produit.getStock() + ligne.getQuantite());

				produitRepository.save(produit);
			}
		}

		commande.setStatut(cible);

		Commande updatedCommande = commandeRepository.save(commande);

		return mapper.toResponse(updatedCommande);
	}
}
