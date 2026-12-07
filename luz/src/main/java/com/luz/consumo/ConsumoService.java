package com.luz.consumo;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Proporciona consultas de consumo y adeudo para el módulo de consumo.
 */
@Service
public class ConsumoService {

	private final ConsumoRepository consumoRepository;
	private final AdeudoRepository adeudoRepository;

	/**
	 * Crea el servicio con los repositorios del módulo de consumo.
	 *
	 * @param consumoRepository repositorio usado para consultar consumos
	 * @param adeudoRepository repositorio usado para consultar adeudos
	 */
	public ConsumoService(ConsumoRepository consumoRepository, AdeudoRepository adeudoRepository) {
		this.consumoRepository = consumoRepository;
		this.adeudoRepository = adeudoRepository;
	}

	/**
	 * Consulta el consumo más reciente del cliente y el adeudo asociado.
	 *
	 * @param clienteId identificador del cliente
	 * @return los datos del consumo y su adeudo
	 * @throws ResponseStatusException con estado 404 si no existe el consumo o su adeudo
	 */
	public ConsumoVigenteDto consultarConsumoVigente(Long clienteId) {
		Consumo consumo = consumoRepository
				.findFirstByClienteIdOrderByPeriodoFinDescPeriodoInicioDescIdDesc(clienteId)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "No se encontró consumo para el cliente " + clienteId));
		Adeudo adeudo = adeudoRepository.findByConsumo_Id(consumo.getId())
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "No se encontró adeudo para el consumo " + consumo.getId()));

		return new ConsumoVigenteDto(
				consumo.getId(),
				consumo.getClienteId(),
				consumo.getPeriodoInicio(),
				consumo.getPeriodoFin(),
				consumo.getKwh(),
				consumo.getImporte(),
				adeudo.getId(),
				adeudo.getImporteOriginal(),
				adeudo.getSaldoPendiente(),
				adeudo.getEstado());
	}
}
