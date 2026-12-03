package com.shopsmart.repository;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import com.shopsmart.entity.Produit;

public interface ProduitRepository extends JpaRepository<Produit, Long> {

	boolean existsByReferenceIgnoreCase(String reference);

	boolean existsByReferenceIgnoreCaseAndIdNot(String reference, Long id);

	List<Produit> findByCategorieIgnoreCase(String categorie, Sort sort);
}