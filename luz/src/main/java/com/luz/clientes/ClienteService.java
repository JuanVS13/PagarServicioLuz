package com.luz.clientes;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

/**
 * Proporciona búsquedas de clientes por número de servicio.
 */
@Service
public class ClienteService {

	private final ClienteRepository clienteRepository;

	/**
	 * Crea el servicio con el repositorio de clientes.
	 *
	 * @param clienteRepository repositorio usado para consultar clientes
	 */
	public ClienteService(ClienteRepository clienteRepository) {
		this.clienteRepository = clienteRepository;
	}

	/**
	 * Busca clientes cuyo número de servicio comienza con el prefijo indicado.
	 * El límite efectivo se ajusta al intervalo de uno a diez resultados.
	 *
	 * @param prefijo comienzo del número de servicio buscado
	 * @param limite cantidad máxima solicitada de resultados
	 * @return lista de clientes coincidentes, limitada a un máximo de diez elementos
	 */
	public List<Cliente> buscarPorNumeroServicio(String prefijo, int limite) {
		int resultadosPorPagina = Math.max(1, Math.min(limite, 10));
		return clienteRepository.findByNumeroServicioStartingWith(
				prefijo, PageRequest.of(0, resultadosPorPagina));
	}
}
