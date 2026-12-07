package com.luz.consumo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
class ConsumoRepositoryTest {

	@Autowired
	private ConsumoRepository consumoRepository;

	@Autowired
	private AdeudoRepository adeudoRepository;

	@Test
	void encuentraElConsumoMasRecientePorFinYInicioDePeriodo() {
		Consumo anterior = consumo(5L, LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 31));
		Consumo reciente = consumo(5L, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 30));
		consumoRepository.saveAndFlush(anterior);
		Consumo guardadoReciente = consumoRepository.saveAndFlush(reciente);

		assertEquals(
				guardadoReciente.getId(),
				consumoRepository
						.findFirstByClienteIdOrderByPeriodoFinDescPeriodoInicioDescIdDesc(5L)
						.orElseThrow()
						.getId());
	}

	@Test
	void devuelveVacioCuandoElConsumoNoTieneAdeudo() {
		Consumo consumo = consumoRepository.saveAndFlush(
				consumo(5L, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 30)));

		assertTrue(adeudoRepository.findByConsumo_Id(consumo.getId()).isEmpty());
	}

	private Consumo consumo(Long clienteId, LocalDate inicio, LocalDate fin) {
		Consumo consumo = new Consumo();
		consumo.setClienteId(clienteId);
		consumo.setPeriodoInicio(inicio);
		consumo.setPeriodoFin(fin);
		consumo.setKwh(new BigDecimal("100.000"));
		consumo.setImporte(new BigDecimal("50.00"));
		return consumo;
	}
}
