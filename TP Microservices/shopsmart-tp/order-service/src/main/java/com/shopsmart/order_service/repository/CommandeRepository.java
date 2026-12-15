package com.shopsmart.order_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shopsmart.order_service.domain.Commande;

public interface CommandeRepository extends JpaRepository<Commande, Long> {
}