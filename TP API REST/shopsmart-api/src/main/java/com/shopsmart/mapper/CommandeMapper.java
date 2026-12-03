
package com.shopsmart.mapper;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Component;

import com.shopsmart.dto.CommandeResponseDTO;
import com.shopsmart.dto.LigneCommandeResponseDTO;
import com.shopsmart.entity.Commande;
import com.shopsmart.entity.LigneCommande;

@Component
public class CommandeMapper {

	public CommandeResponseDTO toResponse(Commande c) {

		List<LigneCommandeResponseDTO> lignes = c.getLignes().stream().map(this::toLigneResponse).toList();

		BigDecimal total = lignes.stream().map(LigneCommandeResponseDTO::sousTotal).reduce(BigDecimal.ZERO,
				BigDecimal::add);

		String clientNom = c.getClient().getPrenom() + " " + c.getClient().getNom();

		return new CommandeResponseDTO(c.getId(), c.getDateCommande(), c.getStatut(), c.getClient().getId(), clientNom,
				lignes, total);
	}

	private LigneCommandeResponseDTO toLigneResponse(LigneCommande ligne) {

		BigDecimal sousTotal = ligne.getPrixUnitaire().multiply(BigDecimal.valueOf(ligne.getQuantite()));

		return new LigneCommandeResponseDTO(ligne.getProduit().getId(), ligne.getProduit().getNom(),
				ligne.getQuantite(), ligne.getPrixUnitaire(), sousTotal);
	}
}
