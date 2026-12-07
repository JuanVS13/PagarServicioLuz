package com.luz.consumo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AdeudoRepository extends JpaRepository<Adeudo, Long> {

	/**
	 * Busca el adeudo asociado a un consumo.
	 *
	 * @param consumoId identificador del consumo
	 * @return el adeudo asociado, si existe
	 */
	Optional<Adeudo> findByConsumo_Id(Long consumoId);
}
