package com.luz.consumo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expone las operaciones HTTP de consulta de consumo.
 */
@RestController
public class ConsumoController {

	private final ConsumoService consumoService;

	/**
	 * Crea el controlador con el servicio de consumo.
	 *
	 * @param consumoService servicio que consulta el consumo vigente
	 */
	public ConsumoController(ConsumoService consumoService) {
		this.consumoService = consumoService;
	}

	/**
	 * Obtiene el consumo más reciente y su adeudo para un cliente.
	 *
	 * @param clienteId identificador del cliente
	 * @return consumo y adeudo asociados
	 */
	@GetMapping("/api/clientes/{clienteId}/consumo-vigente")
	public ConsumoVigenteDto consultarConsumoVigente(@PathVariable Long clienteId) {
		return consumoService.consultarConsumoVigente(clienteId);
	}
}
