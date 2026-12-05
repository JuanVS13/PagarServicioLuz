package com.luz.pagos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
class RegistrarPagoServiceTest {

	@Autowired
	private PagoRepository pagoRepository;

	@Test
	void autorizaElPagoUsandoSoloLosUltimosCuatroDigitos() {
		PasarelaPagoFalsa pasarela = new PasarelaPagoFalsa();
		RegistrarPagoService servicio = new RegistrarPagoService(
				pagoRepository,
				pasarela,
				new ValidadorLuhn());
		Long adeudoId = 42L;
		BigDecimal importe = new BigDecimal("125.50");

		servicio.registrar(adeudoId, "4111111111111111", importe, "clave-123");

		assertEquals(1, pasarela.autorizaciones.size());
		Autorizacion autorizacion = pasarela.autorizaciones.get(0);
		assertEquals(adeudoId, autorizacion.adeudoId());
		assertEquals("1111", autorizacion.tarjetaUltimos4());
		assertEquals(importe, autorizacion.importe());
	}

	@Test
	void rechazaUnSegundoPagoParaElMismoAdeudoSinAutorizarloNiGuardarlo() {
		PasarelaPagoFalsa pasarela = new PasarelaPagoFalsa();
		RegistrarPagoService servicio = new RegistrarPagoService(
				pagoRepository,
				pasarela,
				new ValidadorLuhn());
		Long adeudoId = 42L;
		BigDecimal importe = new BigDecimal("125.50");

		servicio.registrar(adeudoId, "4111111111111111", importe, "clave-123");

		assertThrows(PagoDuplicadoException.class,
				() -> servicio.registrar(adeudoId, "4111111111111111", importe, "clave-456"));
		assertEquals(1, pasarela.autorizaciones.size());
		assertEquals(1, pagoRepository.count());
	}

	private static class PasarelaPagoFalsa implements PasarelaPago {

		private final List<Autorizacion> autorizaciones = new ArrayList<>();

		@Override
		public String autorizar(Long adeudoId, String tarjetaUltimos4, BigDecimal importe) {
			autorizaciones.add(new Autorizacion(adeudoId, tarjetaUltimos4, importe));
			return "folio-prueba";
		}
	}

	private record Autorizacion(Long adeudoId, String tarjetaUltimos4, BigDecimal importe) {
	}
}
