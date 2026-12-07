package com.luz.pagos;

import java.math.BigDecimal;

/**
 * Define la operación para solicitar autorización de pago a una pasarela.
 */
public interface PasarelaPago {

	/**
	 * Solicita autorización para pagar un adeudo.
	 *
	 * @param adeudoId identificador del adeudo asociado al pago
	 * @param tarjetaUltimos4 últimos cuatro dígitos de la tarjeta
	 * @param importe importe que se desea autorizar
	 * @return folio de autorización emitido por la pasarela
	 */
	String autorizar(Long adeudoId, String tarjetaUltimos4, BigDecimal importe);
}
