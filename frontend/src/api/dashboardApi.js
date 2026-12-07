import axiosClient from "./axiosClient.js";

/**
 * Pide al backend el resumen del mes actual: total, totales por categoría y estado del presupuesto.
 *
 * @returns {Promise<Object>} datos del resumen (anio, mes, totalMes, totalesPorCategoria y presupuesto)
 */
export async function obtenerDashboard () {

	const respuesta = await axiosClient.get ("/dashboard");
	return respuesta.data;

}
