package com.luz.pagos;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

/**
 * Registra pagos aprobados para adeudos mediante una pasarela de pago.
 */
@Service
public class RegistrarPagoService {

	private final PagoRepository pagoRepository;
	private final PasarelaPago pasarelaPago;
	private final ValidadorLuhn validadorLuhn;

	/**
	 * Crea el servicio con sus dependencias de persistencia, autorización y validación.
	 *
	 * @param pagoRepository repositorio donde se consultan y guardan los pagos
	 * @param pasarelaPago pasarela que autoriza el pago
	 * @param validadorLuhn validador del número de tarjeta
	 */
	public RegistrarPagoService(
			PagoRepository pagoRepository,
			PasarelaPago pasarelaPago,
			ValidadorLuhn validadorLuhn) {
		this.pagoRepository = pagoRepository;
		this.pasarelaPago = pasarelaPago;
		this.validadorLuhn = validadorLuhn;
	}

	/**
	 * Valida la tarjeta, solicita la autorización y guarda el pago aprobado.
	 *
	 * @param adeudoId identificador del adeudo que se pagará
	 * @param numeroTarjeta número completo de la tarjeta, usado solo para validarlo y extraer sus últimos cuatro dígitos
	 * @param importe importe que se cobrará
	 * @param idempotencyKey clave de idempotencia asociada al pago
	 * @return pago aprobado que quedó guardado
	 * @throws PagoDuplicadoException si ya existe un pago para el adeudo
	 * @throws IllegalArgumentException si el número de tarjeta no es válido
	 */
	public Pago registrar(Long adeudoId, String numeroTarjeta, BigDecimal importe, String idempotencyKey) {
		if (pagoRepository.existsByAdeudoId(adeudoId)) {
			throw new PagoDuplicadoException(adeudoId);
		}

		if (!validadorLuhn.esValido(numeroTarjeta) || numeroTarjeta.length() < 4) {
			throw new IllegalArgumentException("Número de tarjeta inválido");
		}

		String tarjetaUltimos4 = numeroTarjeta.substring(numeroTarjeta.length() - 4);
		String folio = pasarelaPago.autorizar(adeudoId, tarjetaUltimos4, importe);

		Pago pago = new Pago();
		pago.setAdeudoId(adeudoId);
		pago.setIdempotencyKey(idempotencyKey);
		pago.setImporte(importe);
		pago.setTarjetaUltimos4(tarjetaUltimos4);
		pago.setFolio(folio);
		pago.setEstado(Pago.Estado.APROBADO);
		return pagoRepository.save(pago);
	}
}
