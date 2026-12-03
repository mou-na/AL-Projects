package com.shopsmart.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shopsmart.entity.Client;

public interface ClientRepository extends JpaRepository<Client, Long> {

	boolean existsByEmailIgnoreCase(String email);

	boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

}