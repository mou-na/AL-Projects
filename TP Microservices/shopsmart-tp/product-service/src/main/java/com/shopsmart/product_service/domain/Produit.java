package com.shopsmart.product_service.domain;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "produit")
public class Produit {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String reference;
	private String nom;
	private BigDecimal prix;
	private int stock;

	protected Produit() {
	}

	public Long getId() {
		return id;
	}

	public String getReference() {
		return reference;
	}

	public String getNom() {
		return nom;
	}

	public BigDecimal getPrix() {
		return prix;
	}

	public int getStock() {
		return stock;
	}

	public void setStock(int stock) {
		this.stock = stock;
	}
}
