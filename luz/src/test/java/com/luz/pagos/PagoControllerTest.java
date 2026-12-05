package com.luz.pagos;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PagoController.class)
class PagoControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private RegistrarPagoService registrarPagoService;

	@Test
	void registraPagoYDevuelveUnReciboSinExponerLaTarjetaCompleta() throws Exception {
		Pago pago = new Pago();
		pago.setFolio("folio-123");
		pago.setAdeudoId(42L);
		pago.setTarjetaUltimos4("1111");
		pago.setImporte(new BigDecimal("125.50"));
		pago.setEstado(Pago.Estado.APROBADO);
		when(registrarPagoService.registrar(
				42L, "4111111111111111", new BigDecimal("125.50"), "clave-123"))
				.thenReturn(pago);

		String respuesta = mockMvc.perform(post("/api/pagos")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "adeudoId": 42,
								  "numeroTarjeta": "4111111111111111",
								  "importe": 125.50,
								  "idempotencyKey": "clave-123"
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.folio").value("folio-123"))
				.andExpect(jsonPath("$.adeudoId").value(42))
				.andExpect(jsonPath("$.tarjetaUltimos4").value("1111"))
				.andExpect(jsonPath("$.importe").value(125.50))
				.andExpect(jsonPath("$.estado").value("APROBADO"))
				.andReturn()
				.getResponse()
				.getContentAsString();

		verify(registrarPagoService).registrar(
				42L, "4111111111111111", new BigDecimal("125.50"), "clave-123");
		org.junit.jupiter.api.Assertions.assertFalse(respuesta.contains("4111111111111111"));
	}

	@Test
	void respondeConflictoCuandoElPagoEstaDuplicado() throws Exception {
		when(registrarPagoService.registrar(
				42L, "4111111111111111", new BigDecimal("125.50"), "clave-123"))
				.thenThrow(new PagoDuplicadoException(42L));

		mockMvc.perform(post("/api/pagos")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "adeudoId": 42,
								  "numeroTarjeta": "4111111111111111",
								  "importe": 125.50,
								  "idempotencyKey": "clave-123"
								}
								"""))
				.andExpect(status().isConflict());
	}

	@Test
	void respondeSolicitudIncorrectaCuandoLaTarjetaEsInvalida() throws Exception {
		when(registrarPagoService.registrar(
				42L, "1234", new BigDecimal("125.50"), "clave-123"))
				.thenThrow(new IllegalArgumentException("Número de tarjeta inválido"));

		mockMvc.perform(post("/api/pagos")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "adeudoId": 42,
								  "numeroTarjeta": "1234",
								  "importe": 125.50,
								  "idempotencyKey": "clave-123"
								}
								"""))
				.andExpect(status().isBadRequest());
	}
}
