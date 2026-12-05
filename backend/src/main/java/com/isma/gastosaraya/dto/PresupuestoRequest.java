package com.isma.gastosaraya.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Datos que envía el cliente para fijar el presupuesto de un mes.
 * El año y el mes llegan en la ruta, y el usuario sale del token.
 */
@Getter
@Setter
@NoArgsConstructor
public class PresupuestoRequest {

	@NotNull (message = "Introduce el importe del presupuesto.")
	@Positive (message = "El presupuesto debe ser mayor que 0.")
	@Digits (integer = 10, fraction = 3, message = "El presupuesto puede tener como mucho 10 dígitos enteros y 2 decimales.")
	private BigDecimal importe;

}
