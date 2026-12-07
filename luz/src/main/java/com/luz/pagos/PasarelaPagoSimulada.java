package com.luz.pagos;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.stereotype.Component;

/**
 * Implementación simulada de una pasarela que genera folios de autorización.
 */
@Component
public class PasarelaPagoSimulada implements PasarelaPago {

	/**
	 * Simula la autorización de un pago y genera un folio único.
	 *
	 * @param adeudoId identificador del adeudo asociado al pago
	 * @param tarjetaUltimos4 últimos cuatro dígitos de la tarjeta
	 * @param importe importe que se desea autorizar
	 * @return folio simulado con prefijo {@code SIM-}
	 */
	@Override
	public String autorizar(Long adeudoId, String tarjetaUltimos4, BigDecimal importe) {
		return "SIM-" + UUID.randomUUID();
	}
}
