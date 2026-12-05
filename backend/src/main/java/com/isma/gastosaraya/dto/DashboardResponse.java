package com.isma.gastosaraya.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * Datos del resumen de un mes: total gastado, gasto por categoría (de mayor a menor) y estado del presupuesto.
 */
@Getter
@Setter
@NoArgsConstructor
public class DashboardResponse {

	private Integer anio;
	private Integer mes;
	private BigDecimal totalMes;
	private List <TotalCategoriaResponse> totalesPorCategoria;
	private PresupuestoResponse presupuesto;

}
