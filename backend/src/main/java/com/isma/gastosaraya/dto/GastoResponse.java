package com.isma.gastosaraya.dto;

import com.isma.gastosaraya.model.MetodoPago;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Datos de un gasto que se devuelven al cliente.
 * Nunca incluye el usuario ni el campo eliminado.
 * La categoría y el método de pago llevan también su texto
 * visible para que el cliente no tenga que buscarlo.
 */
@Getter
@Setter
@NoArgsConstructor
public class GastoResponse {

	private Long id;
	private String nombre;
	private BigDecimal importe;
	private LocalDate fecha;
	private Long categoriaId;
	private String categoriaNombre;
	private MetodoPago metodoPago;
	private String metodoPagoNombre;
	private String descripcion;

}
