package com.shopsmart.product_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shopsmart.product_service.domain.Produit;

public interface ProduitRepository extends JpaRepository<Produit, Long> {
}
