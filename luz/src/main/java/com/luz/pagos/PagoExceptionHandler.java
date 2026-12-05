package com.luz.pagos;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = PagoController.class)
public class PagoExceptionHandler {

	@ExceptionHandler(PagoDuplicadoException.class)
	public ResponseEntity<Map<String, String>> pagoDuplicado(PagoDuplicadoException exception) {
		return ResponseEntity.status(HttpStatus.CONFLICT)
				.body(Map.of("mensaje", exception.getMessage()));
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Map<String, String>> solicitudInvalida(IllegalArgumentException exception) {
		return ResponseEntity.badRequest()
				.body(Map.of("mensaje", exception.getMessage()));
	}
}
