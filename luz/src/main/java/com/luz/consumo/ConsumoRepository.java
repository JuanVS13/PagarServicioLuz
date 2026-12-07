package com.luz.consumo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsumoRepository extends JpaRepository<Consumo, Long> {

	/**
	 * Encuentra el consumo más reciente de un cliente según el período facturado.
	 *
	 * @param clienteId identificador del cliente
	 * @return el consumo más reciente, si existe
	 */
	Optional<Consumo> findFirstByClienteIdOrderByPeriodoFinDescPeriodoInicioDescIdDesc(Long clienteId);
}
