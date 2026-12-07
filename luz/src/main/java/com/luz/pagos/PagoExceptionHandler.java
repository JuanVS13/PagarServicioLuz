package com.luz.pagos;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Convierte excepciones del controlador de pagos en respuestas HTTP comprensibles.
 */
@RestControllerAdvice(assignableTypes = PagoController.class)
public class PagoExceptionHandler {

	/**
	 * Convierte un intento de pago duplicado en una respuesta HTTP 409.
	 *
	 * @param exception excepción que describe el pago duplicado
	 * @return respuesta HTTP 409 con el mensaje de la excepción
	 */
	@ExceptionHandler(PagoDuplicadoException.class)
	public ResponseEntity<Map<String, String>> pagoDuplicado(PagoDuplicadoException exception) {
		return ResponseEntity.status(HttpStatus.CONFLICT)
				.body(Map.of("mensaje", exception.getMessage()));
	}

	/**
	 * Convierte una solicitud inválida en una respuesta HTTP 400.
	 *
	 * @param exception excepción que describe el error de validación
	 * @return respuesta HTTP 400 con el mensaje de la excepción
	 */
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Map<String, String>> solicitudInvalida(IllegalArgumentException exception) {
		return ResponseEntity.badRequest()
				.body(Map.of("mensaje", exception.getMessage()));
	}
}
