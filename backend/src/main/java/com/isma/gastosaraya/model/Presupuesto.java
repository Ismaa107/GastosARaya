package com.isma.gastosaraya.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Representa el presupuesto que un usuario fija para un mes concreto.
 * Hay como mucho uno por usuario, año y mes, y se quita borrando la fila (borrado físico).
 */
@Entity
@Table (name = "presupuestos")
@Getter
@Setter
@NoArgsConstructor
public class Presupuesto {

	@Id
	@GeneratedValue (strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne (fetch = FetchType.LAZY)
	@JoinColumn (name = "usuario_id", nullable = false)
	private Usuario usuario;

	@Column (nullable = false)
	private Integer anio;

	@Column (nullable = false)
	private Integer mes;

	@Column (nullable = false, precision = 12, scale = 2)
	private BigDecimal importe;

}
