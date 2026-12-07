package com.luz.pagos;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ValidadorLuhnTest {

	private final ValidadorLuhn validador = new ValidadorLuhn();

	@Test
	void aceptaNumeroDePruebaValido() {
		assertTrue(validador.esValido("4111111111111111"));
	}

	@Test
	void rechazaNumeroConDigitoDeControlAlterado() {
		assertFalse(validador.esValido("4111111111111112"));
	}

	@Test
	void rechazaLetrasOSimbolos() {
		assertFalse(validador.esValido("4111-ABCD-1111-1111"));
	}

	@Test
	void rechazaNumeroVacio() {
		assertFalse(validador.esValido(""));
	}

	@Test
	void rechazaNumeroNulo() {
		assertFalse(validador.esValido(null));
	}
}
