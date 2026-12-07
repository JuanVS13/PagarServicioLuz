package com.luz.clientes;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
	List<Cliente> findByNumeroServicioStartingWith(String prefijo, Pageable pageable);
}
