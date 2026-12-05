package com.luz.pagos;

import java.math.BigDecimal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PagoController {

	private final RegistrarPagoService registrarPagoService;

	public PagoController(RegistrarPagoService registrarPagoService) {
		this.registrarPagoService = registrarPagoService;
	}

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

	public record SolicitudPago(
			Long adeudoId,
			String numeroTarjeta,
			BigDecimal importe,
			String idempotencyKey) {
	}

	public record ReciboPagoDto(
			String folio,
			Long adeudoId,
			String tarjetaUltimos4,
			BigDecimal importe,
			Pago.Estado estado) {
	}
}
