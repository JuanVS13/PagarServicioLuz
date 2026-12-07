package com.luz.pagos;

import org.springframework.stereotype.Component;

/**
 * Comprueba la validez de números de tarjeta mediante el algoritmo de Luhn.
 */
@Component
public class ValidadorLuhn {

	/**
	 * Indica si el número recibido contiene únicamente dígitos y supera la comprobación de Luhn.
	 *
	 * @param numeroTarjeta número de tarjeta que se comprobará
	 * @return {@code true} si el número supera la validación; {@code false} si es nulo, vacío, contiene caracteres no numéricos o no supera Luhn
	 */
	public boolean esValido(String numeroTarjeta) {
		if (numeroTarjeta == null || numeroTarjeta.isEmpty() || !contieneSoloDigitos(numeroTarjeta)) {
			return false;
		}

		return calcularSumaLuhn(numeroTarjeta) % 10 == 0;
	}

	private boolean contieneSoloDigitos(String numeroTarjeta) {
		for (int indice = 0; indice < numeroTarjeta.length(); indice++) {
			char caracter = numeroTarjeta.charAt(indice);
			if (caracter < '0' || caracter > '9') {
				return false;
			}
		}

		return true;
	}

	private int calcularSumaLuhn(String numeroTarjeta) {
		int suma = 0;
		boolean duplicarDigito = false;
		for (int indice = numeroTarjeta.length() - 1; indice >= 0; indice--) {
			int digito = numeroTarjeta.charAt(indice) - '0';

			if (duplicarDigito) {
				digito *= 2;
				if (digito > 9) {
					digito -= 9;
				}
			}
			suma += digito;
			duplicarDigito = !duplicarDigito;
		}

		return suma;
	}
}
