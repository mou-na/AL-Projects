package com.shopsmart.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record CommandeRequestDTO(

		@NotNull(message = "L'identifiant du client est obligatoire") Long clientId,

		@NotEmpty(message = "La commande doit contenir au moins une ligne") List<@NotNull(message = "Une ligne de commande est obligatoire") @Valid LigneCommandeRequestDTO> lignes

) {
}