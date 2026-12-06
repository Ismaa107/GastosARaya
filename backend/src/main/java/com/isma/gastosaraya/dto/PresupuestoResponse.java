package com.isma.gastosaraya.dto;

import com.isma.gastosaraya.model.EstadoPresupuesto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Estado del presupuesto de un mes: importe fijado, total gastado, lo que queda,
 * el porcentaje consumido, el estado de aviso y mensaje de aviso.
 * Si el mes no tiene presupuesto, importe, restante y porcentaje,
 * estado y mensaje van a null y solo se informa del total gastado.
 * El restante es negativo cuando se ha superado el presupuesto.
 */
@Getter
@Setter
@NoArgsConstructor
public class PresupuestoResponse {

	private Integer anio;
	private Integer mes;
	private BigDecimal importe;
	private BigDecimal totalGastado;
	private BigDecimal restante;
	private BigDecimal porcentaje;
	private EstadoPresupuesto estado;
	private String mensaje;

}
