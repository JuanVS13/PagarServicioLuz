package com.luz.pagos;

import java.math.BigDecimal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expone las operaciones HTTP para registrar pagos.
 */
@RestController
public class PagoController {

	private final RegistrarPagoService registrarPagoService;

	/**
	 * Crea el controlador con el servicio de registro de pagos.
	 *
	 * @param registrarPagoService servicio que procesa y persiste los pagos
	 */
	public PagoController(RegistrarPagoService registrarPagoService) {
		this.registrarPagoService = registrarPagoService;
	}

	/**
	 * Registra un pago y devuelve su recibo con estado HTTP 201.
	 *
	 * @param solicitud datos del adeudo, la tarjeta, el importe y la clave de idempotencia
	 * @return respuesta HTTP 201 que contiene el recibo del pago
	 * @throws PagoDuplicadoException si ya existe un pago para el adeudo; el manejador del controlador la convierte en HTTP 409
	 * @throws IllegalArgumentException si el número de tarjeta no es válido; el manejador del controlador la convierte en HTTP 400
	 */
	@PostMapping("/api/pagos")
	public ResponseEntity<ReciboPagoDto> registrar(@RequestBody SolicitudPago solicitud) {
		Pago pago = registrarPagoService.registrar(
				solicitud.adeudoId(),
				solicitud.numeroTarjeta(),
				solicitud.importe(),
				solicitud.idempotencyKey());
		ReciboPagoDto recibo = new ReciboPagoDto(
				pago.getFolio(),
				pago.getAdeudoId(),
				pago.getTarjetaUltimos4(),
				pago.getImporte(),
				pago.getEstado());
		return ResponseEntity.status(HttpStatus.CREATED).body(recibo);
	}

	/**
	 * Representa los datos recibidos para solicitar un pago.
	 *
	 * @param adeudoId identificador del adeudo que se pagará
	 * @param numeroTarjeta número completo de la tarjeta
	 * @param importe importe solicitado para el pago
	 * @param idempotencyKey clave de idempotencia de la solicitud
	 */
	public record SolicitudPago(
			Long adeudoId,
			String numeroTarjeta,
			BigDecimal importe,
			String idempotencyKey) {
	}

	/**
	 * Contiene los datos del recibo que se devuelve tras registrar un pago.
	 *
	 * @param folio folio de autorización del pago
	 * @param adeudoId identificador del adeudo pagado
	 * @param tarjetaUltimos4 últimos cuatro dígitos de la tarjeta utilizada
	 * @param importe importe del pago
	 * @param estado estado actual del pago
	 */
	public record ReciboPagoDto(
			String folio,
			Long adeudoId,
			String tarjetaUltimos4,
			BigDecimal importe,
			Pago.Estado estado) {
	}
}
