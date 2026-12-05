package com.luz.pagos;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PagoRepository extends JpaRepository<Pago, Long> {
	boolean existsByAdeudoId(Long adeudoId);
}
