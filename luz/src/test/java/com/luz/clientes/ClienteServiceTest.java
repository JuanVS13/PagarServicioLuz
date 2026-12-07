package com.luz.clientes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.stream.LongStream;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;

class ClienteServiceTest {

	private final ClienteRepository clienteRepository = mock(ClienteRepository.class);
	private final ClienteService clienteService = new ClienteService(clienteRepository);

	@Test
	void buscaClientesPorPrefijoYDevuelveCoincidencias() {
		List<Cliente> coincidencias = List.of(
				cliente(1L, "1234"),
				cliente(2L, "1235"));
		when(clienteRepository.findByNumeroServicioStartingWith("12", PageRequest.of(0, 2)))
				.thenReturn(coincidencias);

		List<Cliente> resultado = clienteService.buscarPorNumeroServicio("12", 2);

		assertEquals(coincidencias, resultado);
		verify(clienteRepository).findByNumeroServicioStartingWith("12", PageRequest.of(0, 2));
	}

	@Test
	void limitaLaBusquedaAUnResultadoCuandoLimiteEsMenorQueUno() {
		List<Cliente> coincidencias = List.of(cliente(1L, "1234"));
		when(clienteRepository.findByNumeroServicioStartingWith("12", PageRequest.of(0, 1)))
				.thenReturn(coincidencias);

		List<Cliente> resultado = clienteService.buscarPorNumeroServicio("12", 0);

		assertEquals(coincidencias, resultado);
		verify(clienteRepository).findByNumeroServicioStartingWith("12", PageRequest.of(0, 1));
	}

	@Test
	void limitaLaBusquedaADiezResultadosCuandoLimiteSuperaDiez() {
		List<Cliente> coincidencias = LongStream.rangeClosed(1, 10)
				.mapToObj(id -> cliente(id, "12" + id))
				.toList();
		when(clienteRepository.findByNumeroServicioStartingWith("12", PageRequest.of(0, 10)))
				.thenReturn(coincidencias);

		List<Cliente> resultado = clienteService.buscarPorNumeroServicio("12", 20);

		assertEquals(10, resultado.size());
		verify(clienteRepository).findByNumeroServicioStartingWith("12", PageRequest.of(0, 10));
	}

	@Test
	void devuelveUnaListaVaciaCuandoNoHayCoincidencias() {
		when(clienteRepository.findByNumeroServicioStartingWith("99", PageRequest.of(0, 5)))
				.thenReturn(List.of());

		List<Cliente> resultado = clienteService.buscarPorNumeroServicio("99", 5);

		assertEquals(List.of(), resultado);
		verify(clienteRepository).findByNumeroServicioStartingWith("99", PageRequest.of(0, 5));
	}

	private Cliente cliente(Long id, String numeroServicio) {
		Cliente cliente = new Cliente();
		cliente.setId(id);
		cliente.setNumeroServicio(numeroServicio);
		return cliente;
	}
}
