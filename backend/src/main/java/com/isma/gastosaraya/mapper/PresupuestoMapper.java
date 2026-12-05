package com.isma.gastosaraya.mapper;

import com.isma.gastosaraya.dto.PresupuestoRequest;
import com.isma.gastosaraya.dto.PresupuestoResponse;
import com.isma.gastosaraya.model.Presupuesto;
import com.isma.gastosaraya.model.Usuario;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Convierte entre la entidad Presupuesto y sus DTOs, campo a campo (mapeo manual).
 * Los cálculos restante y porcentaje los hace el servicio.
 */
@Component
public class PresupuestoMapper {

	/**
	 * Crea un presupuesto nuevo con los datos recibidos.
	 *
	 * @param anio año del presupuesto
	 * @param mes mes del presupuesto
	 * @param request importe enviado por el cliente
	 * @param usuario usuario propietario, ya buscado por el servicio
	 * @return presupuesto nuevo, todavía sin guardar
	 */
	public Presupuesto convertirAEntidad (Integer anio, Integer mes, PresupuestoRequest request, Usuario usuario) {

		Presupuesto presupuesto = new Presupuesto ();
		presupuesto.setUsuario (usuario);
		presupuesto.setAnio (anio);
		presupuesto.setMes (mes);
		presupuesto.setImporte (request.getImporte ());

		return presupuesto;

	}

	/**
	 * Crea la respuesta con el año, el mes, el total gastado y si existe, el importe del presupuesto.
	 * El año y el mes llegan aparte porque el presupuesto puede ser null.
	 *
	 * @param anio año consultado
	 * @param mes mes consultado
	 * @param presupuesto presupuesto del mes o null si no tiene
	 * @param totalGastado suma de los gastos del mes
	 * @return respuesta sin restante ni porcentaje (se encarga el servicio)
	 */
	public PresupuestoResponse convertirAResponse (Integer anio, Integer mes, Presupuesto presupuesto, BigDecimal totalGastado) {

		PresupuestoResponse response = new PresupuestoResponse ();
		response.setAnio (anio);
		response.setMes (mes);
		response.setTotalGastado (totalGastado);

		if (presupuesto != null) {

			response.setImporte (presupuesto.getImporte ());

		}

		return response;

	}

}
