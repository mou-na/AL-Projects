package com.shopsmart.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProduitRequestDTO(

		@NotBlank(message = "La référence est obligatoire") @Size(max = 30, message = "30 caractères maximum") String reference,

		@NotBlank(message = "Le nom est obligatoire") @Size(max = 100, message = "100 caractères maximum") String nom,

		String description,

		@NotNull(message = "Le prix est obligatoire") @Positive(message = "Le prix doit être supérieur à zéro") BigDecimal prix,

		@NotNull(message = "Le stock est obligatoire") @PositiveOrZero(message = "Le stock doit être positif ou égal à zéro") Integer stock,

		String categorie

) {
}