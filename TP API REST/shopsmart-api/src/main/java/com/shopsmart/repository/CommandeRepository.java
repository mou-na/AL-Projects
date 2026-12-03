package com.shopsmart.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shopsmart.entity.Commande;

public interface CommandeRepository extends JpaRepository<Commande, Long> {

	boolean existsByClientId(Long clientId);
}
