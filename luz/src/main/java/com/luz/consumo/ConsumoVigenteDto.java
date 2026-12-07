package com.luz.consumo;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Representa un consumo y su adeudo asociado para la consulta vigente.
 *
 * @param consumoId identificador del consumo
 * @param clienteId identificador del cliente
 * @param periodoInicio fecha inicial del período de consumo
 * @param periodoFin fecha final del período de consumo
 * @param kwh energía consumida en kilovatios-hora
 * @param importe importe del consumo
 * @param adeudoId identificador del adeudo
 * @param importeOriginal importe original del adeudo
 * @param saldoPendiente saldo que resta por pagar
 * @param estado estado actual del adeudo
 */
public record ConsumoVigenteDto(
		Long consumoId,
		Long clienteId,
		LocalDate periodoInicio,
		LocalDate periodoFin,
		BigDecimal kwh,
		BigDecimal importe,
		Long adeudoId,
		BigDecimal importeOriginal,
		BigDecimal saldoPendiente,
		Adeudo.Estado estado) {
}
