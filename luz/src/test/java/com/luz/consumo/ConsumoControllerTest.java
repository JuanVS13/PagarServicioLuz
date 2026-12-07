package com.luz.consumo;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@WebMvcTest(ConsumoController.class)
class ConsumoControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ConsumoService consumoService;

	@Test
	void devuelveElConsumoYAdeudoVigentes() throws Exception {
		when(consumoService.consultarConsumoVigente(7L)).thenReturn(new ConsumoVigenteDto(
				34L,
				7L,
				LocalDate.of(2026, 10, 1),
				LocalDate.of(2026, 10, 31),
				new BigDecimal("125.750"),
				new BigDecimal("50.25"),
				82L,
				new BigDecimal("50.25"),
				new BigDecimal("15.25"),
				Adeudo.Estado.PENDIENTE));

		mockMvc.perform(get("/api/clientes/7/consumo-vigente"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.consumoId").value(34))
				.andExpect(jsonPath("$.clienteId").value(7))
				.andExpect(jsonPath("$.periodoInicio").value("2026-10-01"))
				.andExpect(jsonPath("$.periodoFin").value("2026-10-31"))
				.andExpect(jsonPath("$.kwh").value(125.750))
				.andExpect(jsonPath("$.importe").value(50.25))
				.andExpect(jsonPath("$.adeudoId").value(82))
				.andExpect(jsonPath("$.importeOriginal").value(50.25))
				.andExpect(jsonPath("$.saldoPendiente").value(15.25))
				.andExpect(jsonPath("$.estado").value("PENDIENTE"));
	}

	@Test
	void respondeNoEncontradoCuandoNoHayConsumoOAdeudo() throws Exception {
		when(consumoService.consultarConsumoVigente(7L))
				.thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

		mockMvc.perform(get("/api/clientes/7/consumo-vigente"))
				.andExpect(status().isNotFound());
	}
}
