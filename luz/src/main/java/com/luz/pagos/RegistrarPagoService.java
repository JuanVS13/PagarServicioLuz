package com.luz.pagos;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

@Service
public class RegistrarPagoService {

	private final PagoRepository pagoRepository;
	private final PasarelaPago pasarelaPago;
	private final ValidadorLuhn validadorLuhn;

	public RegistrarPagoService(
			PagoRepository pagoRepository,
			PasarelaPago pasarelaPago,
			ValidadorLuhn validadorLuhn) {
		this.pagoRepository = pagoRepository;
		this.pasarelaPago = pasarelaPago;
		this.validadorLuhn = validadorLuhn;
	}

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
