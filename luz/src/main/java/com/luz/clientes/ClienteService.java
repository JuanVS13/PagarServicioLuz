package com.luz.clientes;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class ClienteService {

	private final ClienteRepository clienteRepository;

	public ClienteService(ClienteRepository clienteRepository) {
		this.clienteRepository = clienteRepository;
	}

	public List<Cliente> buscarPorNumeroServicio(String prefijo, int limite) {
		int resultadosPorPagina = Math.max(1, Math.min(limite, 10));
		return clienteRepository.findByNumeroServicioStartingWith(
				prefijo, PageRequest.of(0, resultadosPorPagina));
	}
}
