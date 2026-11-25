package com.luz.pagos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import org.hibernate.annotations.Check;

@Entity
@Table(
		name = "pagos",
		uniqueConstraints = {
				@UniqueConstraint(name = "uk_pagos_adeudo_id", columnNames = "adeudo_id"),
				@UniqueConstraint(name = "uk_pagos_idempotency_key", columnNames = "idempotency_key"),
				@UniqueConstraint(name = "uk_pagos_folio", columnNames = "folio")
		})
@Check(constraints = "importe > 0 AND estado = 'APROBADO'")
public class Pago {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@Column(name = "adeudo_id", nullable = false)
	private Long adeudoId;

	@Column(name = "idempotency_key", nullable = false, length = 128)
	private String idempotencyKey;

	@Column(name = "importe", nullable = false, precision = 12, scale = 2)
	private BigDecimal importe;

	@Column(name = "tarjeta_ultimos4", nullable = false, length = 4, columnDefinition = "CHAR(4)")
	private String tarjetaUltimos4;

	@Column(name = "folio", nullable = false, length = 40)
	private String folio;

	@Enumerated(EnumType.STRING)
	@Column(name = "estado", nullable = false, length = 16)
	private Estado estado;

	@Column(name = "fecha_pago", nullable = false)
	private LocalDateTime fechaPago;

	protected Pago() {
	}

	@PrePersist
	void onCreate() {
		if (fechaPago == null) {
			fechaPago = LocalDateTime.now();
		}
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getAdeudoId() {
		return adeudoId;
	}

	public void setAdeudoId(Long adeudoId) {
		this.adeudoId = adeudoId;
	}

	public String getIdempotencyKey() {
		return idempotencyKey;
	}

	public void setIdempotencyKey(String idempotencyKey) {
		this.idempotencyKey = idempotencyKey;
	}

	public BigDecimal getImporte() {
		return importe;
	}

	public void setImporte(BigDecimal importe) {
		this.importe = importe;
	}

	public String getTarjetaUltimos4() {
		return tarjetaUltimos4;
	}

	public void setTarjetaUltimos4(String tarjetaUltimos4) {
		this.tarjetaUltimos4 = tarjetaUltimos4;
	}

	public String getFolio() {
		return folio;
	}

	public void setFolio(String folio) {
		this.folio = folio;
	}

	public Estado getEstado() {
		return estado;
	}

	public void setEstado(Estado estado) {
		this.estado = estado;
	}

	public LocalDateTime getFechaPago() {
		return fechaPago;
	}

	public void setFechaPago(LocalDateTime fechaPago) {
		this.fechaPago = fechaPago;
	}

	public enum Estado {
		APROBADO
	}
}
