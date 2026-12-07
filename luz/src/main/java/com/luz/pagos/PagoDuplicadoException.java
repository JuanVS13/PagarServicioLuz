package com.luz.pagos;

/**
 * Indica que ya existe un pago asociado al adeudo que se intenta pagar.
 */
public class PagoDuplicadoException extends RuntimeException {

	/**
	 * Crea la excepción para el adeudo que ya tiene un pago registrado.
	 *
	 * @param adeudoId identificador del adeudo duplicado
	 */
	public PagoDuplicadoException(Long adeudoId) {
		super("Ya existe un pago para el adeudo " + adeudoId);
	}
}
