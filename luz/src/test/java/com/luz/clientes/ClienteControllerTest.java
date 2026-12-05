package com.luz.clientes;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ClienteController.class)
class ClienteControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ClienteService clienteService;

	@Test
	void buscaPorPrefijoYDevuelveHastaDiezClientes() throws Exception {
		List<Cliente> clientes = java.util.stream.LongStream.rangeClosed(1, 10)
				.mapToObj(id -> cliente(id, "12" + id))
				.toList();
		when(clienteService.buscarPorNumeroServicio("12", 10)).thenReturn(clientes);

		mockMvc.perform(get("/api/clientes").param("numeroServicio", "12"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(10))
				.andExpect(jsonPath("$[0].numeroServicio").value("121"));

		verify(clienteService).buscarPorNumeroServicio("12", 10);
	}

	private Cliente cliente(Long id, String numeroServicio) {
		Cliente cliente = new Cliente();
		cliente.setId(id);
		cliente.setNumeroServicio(numeroServicio);
		cliente.setNombre("Cliente " + id);
		cliente.setActivo(true);
		return cliente;
	}
}
