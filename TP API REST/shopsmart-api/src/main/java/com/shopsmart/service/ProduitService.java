package com.shopsmart.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopsmart.dto.ProduitRequestDTO;
import com.shopsmart.dto.ProduitResponseDTO;
import com.shopsmart.entity.Produit;
import com.shopsmart.exception.BusinessException;
import com.shopsmart.exception.ResourceNotFoundException;
import com.shopsmart.mapper.ProduitMapper;
import com.shopsmart.repository.LigneCommandeRepository;
import com.shopsmart.repository.ProduitRepository;

@Service
public class ProduitService {

	private final ProduitRepository produitRepository;
	private final ProduitMapper mapper;
	private final LigneCommandeRepository ligneCommandeRepository;

	public ProduitService(ProduitRepository produitRepository, ProduitMapper mapper,
			LigneCommandeRepository ligneCommandeRepository) {

		this.produitRepository = produitRepository;
		this.mapper = mapper;
		this.ligneCommandeRepository = ligneCommandeRepository;
	}

	@Transactional(readOnly = true)
	public List<ProduitResponseDTO> findAll(String categorie) {

		Sort sort = Sort.by("nom");

		List<Produit> produits;

		if (categorie == null || categorie.isBlank()) {
			produits = produitRepository.findAll(sort);
		} else {
			produits = produitRepository.findByCategorieIgnoreCase(categorie, sort);
		}

		return produits.stream().map(mapper::toResponse).toList();
	}

	@Transactional(readOnly = true)
	public ProduitResponseDTO findById(Long id) {

		Produit produit = produitRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Produit introuvable avec l'id " + id));

		return mapper.toResponse(produit);
	}

	@Transactional
	public ProduitResponseDTO create(ProduitRequestDTO dto) {

		if (produitRepository.existsByReferenceIgnoreCase(dto.reference())) {
			throw new BusinessException("Un produit avec cette référence existe déjà");
		}

		if (dto.prix() == null || dto.prix().signum() <= 0) {
			throw new BusinessException("Le prix doit être strictement supérieur à 0");
		}

		if (dto.stock() == null || dto.stock() < 0) {
			throw new BusinessException("Le stock doit être supérieur ou égal à 0");
		}

		Produit produit = mapper.toEntity(dto);

		Produit savedProduit = produitRepository.save(produit);

		return mapper.toResponse(savedProduit);
	}

	@Transactional
	public ProduitResponseDTO update(Long id, ProduitRequestDTO dto) {

		Produit produit = produitRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Produit introuvable avec l'id " + id));

		if (produitRepository.existsByReferenceIgnoreCaseAndIdNot(dto.reference(), id)) {
			throw new BusinessException("Un produit avec cette référence existe déjà");
		}

		if (dto.prix() == null || dto.prix().signum() <= 0) {
			throw new BusinessException("Le prix doit être strictement supérieur à 0");
		}

		if (dto.stock() == null || dto.stock() < 0) {
			throw new BusinessException("Le stock doit être supérieur ou égal à 0");
		}

		mapper.copy(dto, produit);

		Produit updatedProduit = produitRepository.save(produit);

		return mapper.toResponse(updatedProduit);
	}

	@Transactional
	public void delete(Long id) {

		Produit produit = produitRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Produit introuvable avec l'id " + id));

		if (ligneCommandeRepository.existsByProduitId(id)) {
			throw new BusinessException("Impossible de supprimer ce produit : il figure dans une commande");
		}

		produitRepository.delete(produit);
	}
}