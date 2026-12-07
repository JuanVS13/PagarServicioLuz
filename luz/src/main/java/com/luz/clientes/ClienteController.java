package com.luz.clientes;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expone las operaciones HTTP de búsqueda de clientes.
 */
@RestController
public class ClienteController {

	private final ClienteService clienteService;

	/**
	 * Crea el controlador con el servicio de clientes.
	 *
	 * @param clienteService servicio que busca clientes por número de servicio
	 */
	public ClienteController(ClienteService clienteService) {
		this.clienteService = clienteService;
	}

	/**
	 * Busca clientes cuyo número de servicio comienza con el valor indicado.
	 *
	 * @param numeroServicio prefijo del número de servicio que se buscará
	 * @return lista de hasta diez clientes coincidentes
	 */
	@GetMapping("/api/clientes")
	public List<Cliente> buscarPorNumeroServicio(@RequestParam String numeroServicio) {
		return clienteService.buscarPorNumeroServicio(numeroServicio, 10);
	}
}
