package com.luz.consumo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import org.hibernate.annotations.Check;

@Entity
@Table(
		name = "consumos",
		uniqueConstraints = @UniqueConstraint(
				name = "uk_consumos_cliente_periodo",
				columnNames = { "cliente_id", "periodo_inicio", "periodo_fin" }),
		indexes = @Index(name = "idx_consumos_cliente_id", columnList = "cliente_id"))
@Check(constraints = "periodo_inicio <= periodo_fin AND kwh >= 0 AND importe >= 0")
public class Consumo {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@Column(name = "cliente_id", nullable = false)
	private Long clienteId;

	@Column(name = "periodo_inicio", nullable = false)
	private LocalDate periodoInicio;

	@Column(name = "periodo_fin", nullable = false)
	private LocalDate periodoFin;

	@Column(name = "kwh", nullable = false, precision = 12, scale = 3)
	private BigDecimal kwh;

	@Column(name = "importe", nullable = false, precision = 12, scale = 2)
	private BigDecimal importe;

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	protected Consumo() {
	}

	@PrePersist
	void onCreate() {
		if (createdAt == null) {
			createdAt = LocalDateTime.now();
		}
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getClienteId() {
		return clienteId;
	}

	public void setClienteId(Long clienteId) {
		this.clienteId = clienteId;
	}

	public LocalDate getPeriodoInicio() {
		return periodoInicio;
	}

	public void setPeriodoInicio(LocalDate periodoInicio) {
		this.periodoInicio = periodoInicio;
	}

	public LocalDate getPeriodoFin() {
		return periodoFin;
	}

	public void setPeriodoFin(LocalDate periodoFin) {
		this.periodoFin = periodoFin;
	}

	public BigDecimal getKwh() {
		return kwh;
	}

	public void setKwh(BigDecimal kwh) {
		this.kwh = kwh;
	}

	public BigDecimal getImporte() {
		return importe;
	}

	public void setImporte(BigDecimal importe) {
		this.importe = importe;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}
}
