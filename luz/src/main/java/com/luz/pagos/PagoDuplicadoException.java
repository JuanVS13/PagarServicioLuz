package com.luz.pagos;

public class PagoDuplicadoException extends RuntimeException {

	public PagoDuplicadoException(Long adeudoId) {
		super("Ya existe un pago para el adeudo " + adeudoId);
	}
}
