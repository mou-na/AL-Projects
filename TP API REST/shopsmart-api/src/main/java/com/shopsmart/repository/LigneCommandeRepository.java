package com.shopsmart.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shopsmart.entity.LigneCommande;

public interface LigneCommandeRepository extends JpaRepository<LigneCommande, Long> {

	boolean existsByProduitId(Long produitId);
}
