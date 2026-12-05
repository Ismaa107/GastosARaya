package com.isma.gastosaraya.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Estado del presupuesto de un mes: importe fijado, total gastado, lo que queda y el porcentaje consumido.
 * Si el mes no tiene presupuesto, importe, restante y porcentaje van a null y solo se informa del total gastado.
 * El restante es negativo cuando se ha superado el presupuesto.
 * ???En el paso 6.5 se añaden el estado y el mensaje del aviso.???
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

}
