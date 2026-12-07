package com.luz.consumo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class ConsumoServiceTest {

	private final ConsumoRepository consumoRepository = mock(ConsumoRepository.class);
	private final AdeudoRepository adeudoRepository = mock(AdeudoRepository.class);
	private final ConsumoService consumoService = new ConsumoService(consumoRepository, adeudoRepository);

	@Test
	void devuelveElConsumoMasRecienteConSuAdeudoYEstado() {
		Consumo consumo = consumo(34L, 7L);
		Adeudo adeudo = adeudo(82L, consumo, Adeudo.Estado.LIQUIDADO);
		when(consumoRepository.findFirstByClienteIdOrderByPeriodoFinDescPeriodoInicioDescIdDesc(7L))
				.thenReturn(Optional.of(consumo));
		when(adeudoRepository.findByConsumo_Id(34L)).thenReturn(Optional.of(adeudo));

		ConsumoVigenteDto resultado = consumoService.consultarConsumoVigente(7L);

		assertEquals(34L, resultado.consumoId());
		assertEquals(7L, resultado.clienteId());
		assertEquals(LocalDate.of(2026, 10, 1), resultado.periodoInicio());
		assertEquals(LocalDate.of(2026, 10, 31), resultado.periodoFin());
		assertEquals(new BigDecimal("125.750"), resultado.kwh());
		assertEquals(new BigDecimal("50.25"), resultado.importe());
		assertEquals(82L, resultado.adeudoId());
		assertEquals(new BigDecimal("50.25"), resultado.importeOriginal());
		assertEquals(new BigDecimal("0.00"), resultado.saldoPendiente());
		assertEquals(Adeudo.Estado.LIQUIDADO, resultado.estado());
	}

	@Test
	void respondeNoEncontradoCuandoElClienteNoTieneConsumos() {
		when(consumoRepository.findFirstByClienteIdOrderByPeriodoFinDescPeriodoInicioDescIdDesc(7L))
				.thenReturn(Optional.empty());

		ResponseStatusException exception = assertThrows(
				ResponseStatusException.class,
				() -> consumoService.consultarConsumoVigente(7L));

		assertEquals(404, exception.getStatusCode().value());
	}

	@Test
	void respondeNoEncontradoCuandoElConsumoMasRecienteNoTieneAdeudo() {
		Consumo consumo = consumo(34L, 7L);
		when(consumoRepository.findFirstByClienteIdOrderByPeriodoFinDescPeriodoInicioDescIdDesc(7L))
				.thenReturn(Optional.of(consumo));
		when(adeudoRepository.findByConsumo_Id(34L)).thenReturn(Optional.empty());

		ResponseStatusException exception = assertThrows(
				ResponseStatusException.class,
				() -> consumoService.consultarConsumoVigente(7L));

		assertEquals(404, exception.getStatusCode().value());
	}

	private Consumo consumo(Long id, Long clienteId) {
		Consumo consumo = new Consumo();
		consumo.setId(id);
		consumo.setClienteId(clienteId);
		consumo.setPeriodoInicio(LocalDate.of(2026, 10, 1));
		consumo.setPeriodoFin(LocalDate.of(2026, 10, 31));
		consumo.setKwh(new BigDecimal("125.750"));
		consumo.setImporte(new BigDecimal("50.25"));
		return consumo;
	}

	private Adeudo adeudo(Long id, Consumo consumo, Adeudo.Estado estado) {
		Adeudo adeudo = new Adeudo();
		adeudo.setId(id);
		adeudo.setConsumo(consumo);
		adeudo.setImporteOriginal(new BigDecimal("50.25"));
		adeudo.setSaldoPendiente(new BigDecimal("0.00"));
		adeudo.setEstado(estado);
		return adeudo;
	}
}
